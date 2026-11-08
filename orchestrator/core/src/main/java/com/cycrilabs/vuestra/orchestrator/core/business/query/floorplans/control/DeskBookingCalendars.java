package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.constraints.NotNull;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationAttachmentDTO;
import com.cycrilabs.vuestra.notifications.api.notifications.entity.NotificationRecipientDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;

/**
 * Calendars of desk bookings in the language of the notifications. Invitations name the sender
 * of the notification emails as organizer; without a sender, they are published instead.
 */
@ApplicationScoped
public class DeskBookingCalendars {
    static final String BOOKING_FILE = "desk-booking.ics";
    static final String SERIES_FILE = "desk-booking-series.ics";
    private static final Pattern ADDRESS = Pattern.compile("^\\s*(.*?)\\s*<([^>]+)>\\s*$");
    private static final String ORGANIZER_NAME = "Vuestra";

    private final Locale locale;
    private final Optional<String> sender;
    private final ZoneId zone;

    public DeskBookingCalendars(
            @ConfigProperty(name = "vuestra.notifications.email.locale", defaultValue = "de")
            final Locale locale,
            @ConfigProperty(name = "vuestra.notifications.email.from")
            final Optional<String> sender,
            @ConfigProperty(name = "vuestra.orchestrator.desk-booking.time-zone",
                    defaultValue = "Europe/Berlin") final ZoneId zone) {
        this.locale = locale;
        this.sender = sender.filter(value -> !value.isBlank());
        this.zone = zone;
    }

    /**
     * The booking as calendar to download.
     */
    public String booking(@NotNull final DeskBookingDTO booking,
            @NotNull final String organization) {
        return DeskBookingCalendar.booking(booking, organization,
                DeskBookingCalendar.Method.PUBLISH, null, locale, zone, Instant.now());
    }

    /**
     * The series as calendar to download.
     */
    public String series(@NotNull final DeskBookingSeriesDTO series,
            @NotNull final String organization) {
        return DeskBookingCalendar.series(series, organization,
                DeskBookingCalendar.Method.PUBLISH, null, locale, Instant.now());
    }

    /**
     * The bookings as calendar feed.
     */
    public String feed(@NotNull final List<DeskBookingDTO> bookings,
            @NotNull final Map<UUID, String> organizations) {
        return DeskBookingCalendar.feed(bookings, organizations, locale, zone, Instant.now());
    }

    /**
     * The booking as invitation, or its cancellation, attached to an email to the recipient.
     */
    public NotificationAttachmentDTO bookingAttachment(@NotNull final DeskBookingDTO booking,
            @NotNull final String organization, final boolean cancelled,
            @NotNull final NotificationRecipientDTO recipient) {
        final DeskBookingCalendar.Method method = method(cancelled);
        return attachment(BOOKING_FILE, method, DeskBookingCalendar.booking(booking,
                organization, method, invite(recipient), locale, zone, Instant.now()));
    }

    /**
     * The series as invitation, or its cancellation, attached to an email to the recipient.
     */
    public NotificationAttachmentDTO seriesAttachment(@NotNull final DeskBookingSeriesDTO series,
            @NotNull final String organization, final boolean cancelled,
            @NotNull final NotificationRecipientDTO recipient) {
        final DeskBookingCalendar.Method method = method(cancelled);
        return attachment(SERIES_FILE, method, DeskBookingCalendar.series(series, organization,
                method, invite(recipient), locale, Instant.now()));
    }

    private DeskBookingCalendar.Method method(final boolean cancelled) {
        if (sender.isEmpty()) {
            return DeskBookingCalendar.Method.PUBLISH;
        }
        return cancelled ? DeskBookingCalendar.Method.CANCEL : DeskBookingCalendar.Method.REQUEST;
    }

    private DeskBookingCalendar.Invite invite(final NotificationRecipientDTO recipient) {
        return sender.map(value -> {
            final Matcher matcher = ADDRESS.matcher(value);
            final String name = matcher.matches() && !matcher.group(1).isBlank()
                    ? matcher.group(1).replace("\"", "") : ORGANIZER_NAME;
            final String email = matcher.matches() ? matcher.group(2) : value.strip();
            return new DeskBookingCalendar.Invite(email, name, recipient.getEmail(),
                    recipient.getName() == null ? recipient.getEmail() : recipient.getName());
        }).orElse(null);
    }

    private static NotificationAttachmentDTO attachment(final String filename,
            final DeskBookingCalendar.Method method, final String content) {
        return new NotificationAttachmentDTO(filename,
                "text/calendar; method=" + method.name() + "; charset=UTF-8", content);
    }
}
