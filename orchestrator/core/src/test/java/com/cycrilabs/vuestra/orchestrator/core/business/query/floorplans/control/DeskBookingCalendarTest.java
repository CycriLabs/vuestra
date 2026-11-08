package com.cycrilabs.vuestra.orchestrator.core.business.query.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.BookingPersonDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingFrequency;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSeriesDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;

class DeskBookingCalendarTest {
    private static final Instant NOW = Instant.parse("2026-11-08T10:15:30Z");
    private static final UUID BOOKING = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SERIES = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private static final UUID ORGANIZATION = UUID.randomUUID();

    private static DeskBookingDTO booking(final LocalDate date) {
        final DeskBookingDTO booking = new DeskBookingDTO();
        booking.setId(BOOKING);
        booking.setOrganizationId(ORGANIZATION);
        booking.setFloorPlanName("HQ, 2nd floor");
        booking.setDeskNumber("A-12");
        booking.setDate(date);
        booking.setSlot(DeskBookingSlot.MORNING);
        booking.setSequence(2);
        return booking;
    }

    private static DeskBookingSeriesDTO series(final LocalDate... occurrences) {
        final DeskBookingSeriesDTO series = new DeskBookingSeriesDTO();
        series.setId(SERIES);
        series.setOrganizationId(ORGANIZATION);
        series.setFloorPlanName("HQ");
        series.setDeskNumber("A-12");
        series.setSlot(DeskBookingSlot.FULL_DAY);
        // a Wednesday; the first date of the recurrence is the Friday
        series.setStartDate(LocalDate.of(2026, 11, 11));
        series.setEndDate(LocalDate.of(2026, 11, 30));
        series.setFrequency(DeskBookingFrequency.WEEKLY);
        series.setInterval(1);
        series.setWeekdays(EnumSet.of(DayOfWeek.MONDAY, DayOfWeek.FRIDAY));
        series.setSequence(3);
        series.setOccurrences(Arrays.stream(occurrences).map(DeskBookingCalendarTest::booking)
                .toList());
        return series;
    }

    private static List<String> lines(final String calendar) {
        assertThat(calendar).endsWith("\r\n");
        return List.of(calendar.replace("\r\n ", "").split("\r\n"));
    }

    @Test
    void writesABookingAsTransparentAllDayEvent() {
        final String calendar = DeskBookingCalendar.booking(booking(LocalDate.of(2026, 11, 10)),
                "Cycrilabs", DeskBookingCalendar.Method.PUBLISH, null, Locale.ENGLISH, NOW);

        assertThat(lines(calendar)).containsExactly(
                "BEGIN:VCALENDAR",
                "VERSION:2.0",
                "PRODID:-//Vuestra//Desk booking//EN",
                "CALSCALE:GREGORIAN",
                "METHOD:PUBLISH",
                "BEGIN:VEVENT",
                "UID:desk-booking-11111111-1111-1111-1111-111111111111@vuestra",
                "DTSTAMP:20261108T101530Z",
                "SEQUENCE:2",
                "DTSTART;VALUE=DATE:20261110",
                "DTEND;VALUE=DATE:20261111",
                "SUMMARY:Desk A-12 · HQ\\, 2nd floor (morning)",
                "LOCATION:Cycrilabs\\, HQ\\, 2nd floor",
                "TRANSP:TRANSPARENT",
                "STATUS:CONFIRMED",
                "END:VEVENT",
                "END:VCALENDAR");
    }

    @Test
    void invitesWithOrganizerAndAttendeeAndCancels() {
        final DeskBookingCalendar.Invite invite = new DeskBookingCalendar.Invite(
                "noreply@example.com", "Vuestra", "alice@example.com", "Doe, Alice");

        assertThat(lines(DeskBookingCalendar.booking(booking(LocalDate.of(2026, 11, 10)),
                "Cycrilabs", DeskBookingCalendar.Method.REQUEST, invite, Locale.GERMAN, NOW)))
                .contains("METHOD:REQUEST",
                        "SUMMARY:Arbeitsplatz A-12 · HQ\\, 2nd floor (vormittags)",
                        "ORGANIZER;CN=Vuestra:mailto:noreply@example.com",
                        "ATTENDEE;CN=\"Doe, Alice\";ROLE=REQ-PARTICIPANT;PARTSTAT=ACCEPTED;"
                                + "RSVP=FALSE:mailto:alice@example.com");
        assertThat(lines(DeskBookingCalendar.booking(booking(LocalDate.of(2026, 11, 10)),
                "Cycrilabs", DeskBookingCalendar.Method.CANCEL, invite, Locale.GERMAN, NOW)))
                .contains("METHOD:CANCEL", "STATUS:CANCELLED");
    }

    @Test
    void namesTheTypeOfTheDeskInTheSummary() {
        final DeskBookingDTO booking = booking(LocalDate.of(2026, 11, 10));
        booking.setDeskType(DeskType.PARKING_SPACE);

        assertThat(lines(DeskBookingCalendar.booking(booking, "Cycrilabs",
                DeskBookingCalendar.Method.PUBLISH, null, Locale.GERMAN, NOW)))
                .anyMatch(line -> line.startsWith("SUMMARY:Parkplatz A-12 · "));
        assertThat(DeskBookingCalendar.noun(DeskType.MEETING_ROOM, false)).isEqualTo("Room");
    }

    @Test
    void writesARoomBookingAsTimedEventThatBlocksTime() {
        final DeskBookingDTO booking = booking(LocalDate.of(2026, 11, 10));
        booking.setDeskType(DeskType.MEETING_ROOM);
        booking.setStartTime(LocalTime.of(9, 0));
        booking.setEndTime(LocalTime.of(10, 30));
        booking.setTitle("Sprint planning");
        booking.setAttendees(List.of(new BookingPersonDTO(UUID.randomUUID(), "Bob", "Builder")));

        final List<String> lines = lines(DeskBookingCalendar.booking(booking, "Cycrilabs",
                DeskBookingCalendar.Method.PUBLISH, null, Locale.ENGLISH,
                ZoneId.of("Europe/Berlin"), NOW));

        assertThat(lines).contains("DTSTART:20261110T080000Z", "DTEND:20261110T093000Z",
                        "TRANSP:OPAQUE", "DESCRIPTION:Attendees: Bob Builder")
                .anyMatch(line -> line.startsWith("SUMMARY:Sprint planning · Room A-12 · "))
                .doesNotContain("TRANSP:TRANSPARENT");
    }

    @Test
    void writesASeriesAsRecurringEventWithoutTheMissingDates() {
        final String calendar = DeskBookingCalendar.series(series(LocalDate.of(2026, 11, 13),
                        LocalDate.of(2026, 11, 20), LocalDate.of(2026, 11, 23),
                        LocalDate.of(2026, 11, 27), LocalDate.of(2026, 11, 30)), "Cycrilabs",
                DeskBookingCalendar.Method.PUBLISH, null, Locale.ENGLISH, NOW);

        assertThat(lines(calendar)).contains(
                "UID:desk-booking-series-22222222-2222-2222-2222-222222222222@vuestra",
                "SEQUENCE:3",
                "DTSTART;VALUE=DATE:20261113",
                "DTEND;VALUE=DATE:20261114",
                "RRULE:FREQ=WEEKLY;INTERVAL=1;BYDAY=MO,FR;WKST=MO;UNTIL=20261130",
                "EXDATE;VALUE=DATE:20261116",
                "SUMMARY:Desk A-12 · HQ (full day)");
    }

    @Test
    void leavesOutTheExceptionsIfEveryDateIsBooked() {
        assertThat(DeskBookingCalendar.series(series(LocalDate.of(2026, 11, 13),
                        LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 20),
                        LocalDate.of(2026, 11, 23), LocalDate.of(2026, 11, 27),
                        LocalDate.of(2026, 11, 30)), "Cycrilabs",
                DeskBookingCalendar.Method.PUBLISH, null, Locale.ENGLISH, NOW))
                .doesNotContain("EXDATE");
    }

    @Test
    void writesADailyRule() {
        final DeskBookingSeriesDTO series = series();
        series.setFrequency(DeskBookingFrequency.DAILY);
        series.setInterval(3);

        assertThat(DeskBookingCalendar.rule(series.recurrence()))
                .isEqualTo("FREQ=DAILY;INTERVAL=3;UNTIL=20261130");
    }

    @Test
    void writesAFeedWithOneEventPerBooking() {
        final DeskBookingDTO other = booking(LocalDate.of(2026, 11, 12));
        other.setId(UUID.randomUUID());
        final List<String> lines = lines(DeskBookingCalendar.feed(
                List.of(booking(LocalDate.of(2026, 11, 10)), other),
                Map.of(ORGANIZATION, "Cycrilabs"), Locale.GERMAN, NOW));

        assertThat(lines).contains("METHOD:PUBLISH", "X-WR-CALNAME:Arbeitsplatzbuchungen");
        assertThat(lines).filteredOn("BEGIN:VEVENT"::equals).hasSize(2);
    }

    @Test
    void foldsLongLinesAfter75Octets() {
        final DeskBookingDTO booking = booking(LocalDate.of(2026, 11, 10));
        booking.setFloorPlanName("Großraumbüro ".repeat(10).strip());
        final String calendar = DeskBookingCalendar.booking(booking, "Cycrilabs",
                DeskBookingCalendar.Method.PUBLISH, null, Locale.GERMAN, NOW);

        for (final String line : calendar.split("\r\n")) {
            assertThat(line.getBytes(StandardCharsets.UTF_8).length).isLessThanOrEqualTo(75);
        }
        assertThat(lines(calendar)).contains("SUMMARY:Arbeitsplatz A-12 · "
                + "Großraumbüro ".repeat(10).strip() + " (vormittags)");
    }

    @Test
    void escapesTextValues() {
        assertThat(ICalendarWriter.escape("a;b,c\\d\ne")).isEqualTo("a\\;b\\,c\\\\d\\ne");
    }
}
