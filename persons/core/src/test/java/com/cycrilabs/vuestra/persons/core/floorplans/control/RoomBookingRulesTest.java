package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.core.floorplans.control.RoomBookingRules.Context;
import com.cycrilabs.vuestra.persons.core.floorplans.control.RoomBookingRules.Range;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class RoomBookingRulesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 11, 9);
    private static final LocalDateTime NOW = TODAY.atTime(10, 5);
    private static final LocalDate TOMORROW = TODAY.plusDays(1);

    private static Range range(final String start, final String end) {
        return new Range(LocalTime.parse(start), LocalTime.parse(end));
    }

    private static Context context(final List<Range> bookings, final int people,
            final List<UUID> notEmployed) {
        return new Context(NOW, LocalTime.of(7, 0), LocalTime.of(20, 0), 120, 4, bookings,
                people, notEmployed);
    }

    private static List<String> errorCodes(final LocalDate date, final Range range,
            final String title, final Context context) {
        return RoomBookingRules.violations(date, range, title, context).stream()
                .map(APIErrorDetailDTO::getErrorCode)
                .toList();
    }

    @Test
    void derivesTheSlotFromTheRange() {
        assertThat(RoomBookingRules.slotOf(range("09:00", "12:00")))
                .isEqualTo(DeskBookingSlot.MORNING);
        assertThat(RoomBookingRules.slotOf(range("12:00", "13:00")))
                .isEqualTo(DeskBookingSlot.AFTERNOON);
        assertThat(RoomBookingRules.slotOf(range("11:45", "12:15")))
                .isEqualTo(DeskBookingSlot.FULL_DAY);
    }

    @Test
    void rangesOverlapUnlessTheyOnlyTouch() {
        assertThat(range("09:00", "10:00").overlaps(range("09:45", "11:00"))).isTrue();
        assertThat(range("09:00", "10:00").overlaps(range("08:00", "12:00"))).isTrue();
        assertThat(range("09:00", "10:00").overlaps(range("10:00", "11:00"))).isFalse();
        assertThat(range("09:00", "10:00").overlaps(range("08:00", "09:00"))).isFalse();
    }

    @Test
    void acceptsAFreeRangeWithinTheRules() {
        assertThat(errorCodes(TOMORROW, range("09:00", "11:00"), "Weekly",
                context(List.of(range("11:00", "12:00")), 4, List.of()))).isEmpty();
    }

    @Test
    void rejectsRangesOffTheQuarterHoursOrEndingBeforeTheStart() {
        final Context context = context(List.of(), 1, List.of());

        assertThat(errorCodes(TOMORROW, range("09:10", "10:00"), "x", context))
                .containsExactly(RoomBookingRules.ROOM_TIME_INVALID);
        assertThat(errorCodes(TOMORROW, range("10:00", "10:00"), "x", context))
                .containsExactly(RoomBookingRules.ROOM_TIME_INVALID);
        assertThat(errorCodes(TOMORROW, range("11:00", "10:00"), "x", context))
                .containsExactly(RoomBookingRules.ROOM_TIME_INVALID);
    }

    @Test
    void rejectsEveryViolatedRule() {
        final UUID outsider = UUID.randomUUID();

        assertThat(errorCodes(TODAY, range("06:30", "10:00"), " ",
                context(List.of(range("09:30", "10:30")), 5, List.of(outsider))))
                .containsExactly(RoomBookingRules.ROOM_TITLE_REQUIRED,
                        RoomBookingRules.ROOM_TIME_IN_PAST,
                        RoomBookingRules.OUTSIDE_OPENING_HOURS,
                        RoomBookingRules.ROOM_MAX_DURATION_EXCEEDED,
                        RoomBookingRules.ROOM_ALREADY_BOOKED,
                        RoomBookingRules.ROOM_CAPACITY_EXCEEDED,
                        RoomBookingRules.ATTENDEE_NOT_EMPLOYED);
    }

    @Test
    void acceptsTodayFromNowOn() {
        assertThat(errorCodes(TODAY, range("10:15", "11:00"), "x",
                context(List.of(), 1, List.of()))).isEmpty();
    }

    @Test
    void checksOpeningHours() {
        assertThat(RoomBookingRules.validOpeningHours(LocalTime.of(7, 0), LocalTime.of(20, 0)))
                .isTrue();
        assertThat(RoomBookingRules.validOpeningHours(LocalTime.of(20, 0), LocalTime.of(7, 0)))
                .isFalse();
        assertThat(RoomBookingRules.validOpeningHours(LocalTime.of(7, 5), LocalTime.of(20, 0)))
                .isFalse();
    }
}
