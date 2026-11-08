package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingFrequency;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingRecurrence;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;

/**
 * Desk bookings as iCalendar events. Slots have no configured hours, so every booking is an
 * all-day event that does not block time ({@code TRANSP:TRANSPARENT}); the summary names the type
 * and number of the desk, the floor plan and the slot. A series is one event with a recurrence rule
 * and an exception for every date of the recurrence without an occurrence. Events are identified by
 * the booking or series and versioned by their revision, so that calendars replace them on updates.
 */
public final class DeskBookingCalendar {
    static final String PRODUCT_ID = "-//Vuestra//Desk booking//EN";
    private static final String UID_DOMAIN = "@vuestra";

    private DeskBookingCalendar() {
    }

    /**
     * How the calendar is meant to be used: published for downloads and feeds, or as invitation
     * and cancellation sent by email.
     */
    public enum Method {
        PUBLISH, REQUEST, CANCEL
    }

    /**
     * The organizer and the attendee of invitations; both are required for {@code REQUEST} and
     * {@code CANCEL}.
     */
    public record Invite(String organizerEmail, String organizerName, String attendeeEmail,
                         String attendeeName) {
    }

    /**
     * A calendar with one booking.
     *
     * @param invite
     *         the organizer and the attendee, for {@code REQUEST} and {@code CANCEL} only
     */
    public static String booking(@NotNull final DeskBookingDTO booking,
            @NotNull final String organization, @NotNull final Method method,
            final Invite invite, @NotNull final Locale locale, @NotNull final Instant now) {
        final ICalendarWriter writer = calendar(method);
        event(writer, booking, organization, method, invite, locale, now);
        return writer.end("VCALENDAR").toString();
    }

    /**
     * A calendar with the series as one recurring event; dates of the recurrence without an
     * occurrence are excluded.
     */
    public static String series(@NotNull final DeskBookingSeriesDTO series,
            @NotNull final String organization, @NotNull final Method method,
            final Invite invite, @NotNull final Locale locale, @NotNull final Instant now) {
        final DeskBookingRecurrence recurrence = series.recurrence();
        final List<LocalDate> dates = recurrence.dates();
        final Set<LocalDate> booked = series.getOccurrences() == null ? Set.of()
                : series.getOccurrences().stream()
                        .map(DeskBookingDTO::getDate)
                        .collect(Collectors.toSet());
        final ICalendarWriter writer = calendar(method);
        writer.begin("VEVENT")
                .text("UID", seriesUid(series.getId()))
                .dateTime("DTSTAMP", now)
                .property("SEQUENCE", String.valueOf(series.getSequence()));
        final LocalDate first = dates.isEmpty() ? series.getStartDate() : dates.getFirst();
        writer.date("DTSTART", first)
                .date("DTEND", first.plusDays(1))
                .property("RRULE", rule(recurrence));
        final List<LocalDate> excluded = dates.stream()
                .filter(date -> !booked.contains(date))
                .toList();
        if (!excluded.isEmpty()) {
            writer.dates("EXDATE", excluded);
        }
        details(writer, series.getDeskType(), series.getDeskNumber(), series.getFloorPlanName(),
                series.getSlot(), organization, method, invite, locale);
        writer.end("VEVENT");
        return writer.end("VCALENDAR").toString();
    }

    /**
     * A published calendar with the bookings as single events, for calendar feeds.
     *
     * @param organizations
     *         names of the organizations of the bookings by ID
     */
    public static String feed(@NotNull final List<DeskBookingDTO> bookings,
            @NotNull final Map<UUID, String> organizations, @NotNull final Locale locale,
            @NotNull final Instant now) {
        final ICalendarWriter writer = calendar(Method.PUBLISH)
                .text("X-WR-CALNAME", Locale.GERMAN.getLanguage().equals(locale.getLanguage())
                        ? "Arbeitsplatzbuchungen" : "Desk bookings");
        for (final DeskBookingDTO booking : bookings) {
            event(writer, booking, organizations.getOrDefault(booking.getOrganizationId(), ""),
                    Method.PUBLISH, null, locale, now);
        }
        return writer.end("VCALENDAR").toString();
    }

    static String bookingUid(final UUID bookingId) {
        return "desk-booking-" + bookingId + UID_DOMAIN;
    }

    static String seriesUid(final UUID seriesId) {
        return "desk-booking-series-" + seriesId + UID_DOMAIN;
    }

    /**
     * The recurrence rule of the series; weeks start on Monday like the recurrence.
     */
    static String rule(final DeskBookingRecurrence recurrence) {
        final StringBuilder rule = new StringBuilder("FREQ=")
                .append(recurrence.frequency().name())
                .append(";INTERVAL=").append(recurrence.interval());
        if (recurrence.frequency() == DeskBookingFrequency.WEEKLY) {
            rule.append(";BYDAY=").append(recurrence.weekdays().stream()
                            .sorted()
                            .map(DeskBookingCalendar::weekday)
                            .collect(Collectors.joining(",")))
                    .append(";WKST=MO");
        }
        return rule.append(";UNTIL=").append(ICalendarWriter.date(recurrence.endDate()))
                .toString();
    }

    private static String weekday(final DayOfWeek day) {
        return day.name().substring(0, 2);
    }

    private static ICalendarWriter calendar(final Method method) {
        return new ICalendarWriter().begin("VCALENDAR")
                .property("VERSION", "2.0")
                .text("PRODID", PRODUCT_ID)
                .property("CALSCALE", "GREGORIAN")
                .property("METHOD", method.name());
    }

    private static void event(final ICalendarWriter writer, final DeskBookingDTO booking,
            final String organization, final Method method, final Invite invite,
            final Locale locale, final Instant now) {
        writer.begin("VEVENT")
                .text("UID", bookingUid(booking.getId()))
                .dateTime("DTSTAMP", now)
                .property("SEQUENCE", String.valueOf(booking.getSequence()))
                .date("DTSTART", booking.getDate())
                .date("DTEND", booking.getDate().plusDays(1));
        details(writer, booking.getDeskType(), booking.getDeskNumber(),
                booking.getFloorPlanName(), booking.getSlot(), organization, method, invite,
                locale);
        writer.end("VEVENT");
    }

    private static void details(final ICalendarWriter writer, final DeskType type,
            final String desk, final String floorPlan, final DeskBookingSlot slot,
            final String organization, final Method method, final Invite invite,
            final Locale locale) {
        final boolean german = Locale.GERMAN.getLanguage().equals(locale.getLanguage());
        writer.text("SUMMARY", noun(type, german) + " " + desk + " · " + floorPlan
                        + " (" + slot(slot, german) + ")")
                .text("LOCATION", organization == null || organization.isBlank() ? floorPlan
                        : organization + ", " + floorPlan)
                .property("TRANSP", "TRANSPARENT")
                .property("STATUS", method == Method.CANCEL ? "CANCELLED" : "CONFIRMED");
        if (method != Method.PUBLISH && invite != null) {
            writer.property("ORGANIZER;CN=" + ICalendarWriter.param(invite.organizerName()),
                            "mailto:" + invite.organizerEmail())
                    .property("ATTENDEE;CN=" + ICalendarWriter.param(invite.attendeeName())
                                    + ";ROLE=REQ-PARTICIPANT;PARTSTAT=ACCEPTED;RSVP=FALSE",
                            "mailto:" + invite.attendeeEmail());
        }
    }

    static String noun(final DeskType type, final boolean german) {
        return switch (type == null ? DeskType.DESK : type) {
            case DESK -> german ? "Arbeitsplatz" : "Desk";
            case PARKING_SPACE -> german ? "Parkplatz" : "Parking space";
            case MEETING_ROOM -> german ? "Raum" : "Room";
        };
    }

    private static String slot(final DeskBookingSlot slot, final boolean german) {
        return switch (slot) {
            case FULL_DAY -> german ? "ganztägig" : "full day";
            case MORNING -> german ? "vormittags" : "morning";
            case AFTERNOON -> german ? "nachmittags" : "afternoon";
        };
    }
}
