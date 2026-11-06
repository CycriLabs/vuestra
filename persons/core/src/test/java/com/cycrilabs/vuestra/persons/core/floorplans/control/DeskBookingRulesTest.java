package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.AFTERNOON;
import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.FULL_DAY;
import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.MORNING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.core.floorplans.control.DeskBookingRules.Closure;
import com.cycrilabs.vuestra.persons.core.floorplans.control.DeskBookingRules.Context;
import com.cycrilabs.vuestra.persons.core.floorplans.control.DeskBookingRules.Policy;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class DeskBookingRulesTest {
    /**
     * A Tuesday.
     */
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 20);

    private static Context context(final List<DeskBookingSlot> deskSlots,
            final List<DeskBookingSlot> personSlots) {
        return new Context(TODAY, 14, true, true, deskSlots, personSlots, Policy.NONE, false);
    }

    private static Context context(final Policy policy) {
        return new Context(TODAY, 14, true, true, List.of(), List.of(), policy, false);
    }

    private static List<String> errorCodes(final LocalDate date, final DeskBookingSlot slot,
            final Context context) {
        try {
            DeskBookingRules.validateBooking(date, slot, context);
        } catch (final InvalidFloorPlanException e) {
            return e.getDetails().stream().map(APIErrorDetailDTO::getErrorCode).toList();
        }
        return List.of();
    }

    @Test
    void fullDayOverlapsHalfDays() {
        assertThat(FULL_DAY.overlaps(MORNING)).isTrue();
        assertThat(AFTERNOON.overlaps(FULL_DAY)).isTrue();
        assertThat(MORNING.overlaps(MORNING)).isTrue();
        assertThat(MORNING.overlaps(AFTERNOON)).isFalse();
    }

    @Test
    void acceptsTodayAndTheLastDayOfTheWindow() {
        assertThat(errorCodes(TODAY, FULL_DAY, context(List.of(), List.of()))).isEmpty();
        assertThat(errorCodes(TODAY.plusDays(14), FULL_DAY, context(List.of(), List.of())))
                .isEmpty();
    }

    @Test
    void rejectsDatesInThePastAndBeyondTheWindow() {
        assertThat(errorCodes(TODAY.minusDays(1), MORNING, context(List.of(), List.of())))
                .containsExactly(DeskBookingRules.DATE_IN_PAST);
        assertThat(errorCodes(TODAY.plusDays(15), MORNING, context(List.of(), List.of())))
                .containsExactly(DeskBookingRules.OUTSIDE_BOOKING_WINDOW);
    }

    @Test
    void acceptsTheOtherHalfOfADesk() {
        assertThat(errorCodes(TODAY, AFTERNOON, context(List.of(MORNING), List.of()))).isEmpty();
    }

    @Test
    void rejectsOverlappingBookingsOfTheDesk() {
        assertThat(errorCodes(TODAY, MORNING, context(List.of(FULL_DAY), List.of())))
                .containsExactly(DeskBookingRules.DESK_ALREADY_BOOKED);
        assertThat(errorCodes(TODAY, FULL_DAY, context(List.of(AFTERNOON), List.of())))
                .containsExactly(DeskBookingRules.DESK_ALREADY_BOOKED);
    }

    @Test
    void acceptsAMorningAndAnAfternoonDeskOfAPerson() {
        assertThat(errorCodes(TODAY, AFTERNOON, context(List.of(), List.of(MORNING)))).isEmpty();
    }

    @Test
    void rejectsOverlappingBookingsOfThePerson() {
        assertThat(errorCodes(TODAY, AFTERNOON, context(List.of(), List.of(FULL_DAY))))
                .containsExactly(DeskBookingRules.PERSON_ALREADY_BOOKED);
    }

    @Test
    void rejectsInactiveDesksAndPersonsNotEmployed() {
        final Context context =
                new Context(TODAY, 14, false, false, List.of(), List.of(), Policy.NONE, false);

        assertThat(errorCodes(TODAY, MORNING, context)).containsExactly(
                DeskBookingRules.DESK_BOOKING_NOT_EMPLOYED, DeskBookingRules.DESK_INACTIVE);
    }

    @Test
    void rejectsWeekdaysThatAreNotBookable() {
        final Policy weekdays = new Policy(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY),
                List.of(), null, Map.of(), 0, 0);
        final LocalDate saturday = LocalDate.of(2026, 10, 24);

        assertThat(errorCodes(TODAY, MORNING, context(weekdays))).isEmpty();
        assertThat(errorCodes(saturday, MORNING, context(weekdays)))
                .containsExactly(DeskBookingRules.WEEKDAY_NOT_BOOKABLE);
    }

    @Test
    void rejectsClosedDaysWithTheReason() {
        final Policy closed = new Policy(EnumSet.allOf(DayOfWeek.class),
                List.of(new Closure(TODAY.minusDays(1), TODAY.plusDays(1), "Renovation")), null,
                Map.of(), 0, 0);

        assertThatThrownBy(() -> DeskBookingRules.validateBooking(TODAY, MORNING,
                context(closed)))
                .isInstanceOfSatisfying(InvalidFloorPlanException.class, e ->
                        assertThat(e.getDetails()).singleElement().satisfies(detail -> {
                            assertThat(detail.getErrorCode())
                                    .isEqualTo(DeskBookingRules.FLOOR_PLAN_CLOSED);
                            assertThat(detail.getDetail()).endsWith("Renovation");
                        }));
        assertThat(errorCodes(TODAY.plusDays(2), MORNING, context(closed))).isEmpty();
    }

    @Test
    void rejectsBookingsBeyondTheCapacity() {
        final Policy full = new Policy(EnumSet.allOf(DayOfWeek.class), List.of(),
                Integer.valueOf(2), Map.of(MORNING, 1L, FULL_DAY, 1L), 0, 0);

        assertThat(errorCodes(TODAY, AFTERNOON, context(full))).isEmpty();
        assertThat(errorCodes(TODAY, MORNING, context(full)))
                .containsExactly(DeskBookingRules.CAPACITY_REACHED);
        assertThat(errorCodes(TODAY, FULL_DAY, context(full)))
                .containsExactly(DeskBookingRules.CAPACITY_REACHED);
    }

    @Test
    void rejectsBookingsBeyondTheUpcomingLimit() {
        final Policy limit = new Policy(EnumSet.allOf(DayOfWeek.class), List.of(), null,
                Map.of(), 3, 2);
        final Policy reached = new Policy(EnumSet.allOf(DayOfWeek.class), List.of(), null,
                Map.of(), 3, 3);
        final Policy unlimited = new Policy(EnumSet.allOf(DayOfWeek.class), List.of(), null,
                Map.of(), 0, 50);

        assertThat(errorCodes(TODAY, MORNING, context(limit))).isEmpty();
        assertThat(errorCodes(TODAY, MORNING, context(reached)))
                .containsExactly(DeskBookingRules.MAX_UPCOMING_BOOKINGS_REACHED);
        assertThat(errorCodes(TODAY, MORNING, context(unlimited))).isEmpty();
    }

    @Test
    void bookingOnBehalfIgnoresTheWindowAndTheUpcomingLimitButNotThePast() {
        final Policy reached = new Policy(EnumSet.allOf(DayOfWeek.class), List.of(), null,
                Map.of(), 3, 3);
        final Context onBehalf =
                new Context(TODAY, 14, true, true, List.of(), List.of(), reached, true);

        assertThat(errorCodes(TODAY.plusDays(30), MORNING, onBehalf)).isEmpty();
        assertThat(errorCodes(TODAY.minusDays(1), MORNING, onBehalf))
                .containsExactly(DeskBookingRules.DATE_IN_PAST);
    }

    @Test
    void bookingOnBehalfKeepsTheOtherRules() {
        final Policy closedAndFull = new Policy(EnumSet.allOf(DayOfWeek.class),
                List.of(new Closure(TODAY, TODAY, null)), Integer.valueOf(1),
                Map.of(MORNING, 1L), 0, 0);
        final Context onBehalf = new Context(TODAY, 14, false, false, List.of(MORNING),
                List.of(MORNING), closedAndFull, true);

        assertThat(errorCodes(TODAY, MORNING, onBehalf)).containsExactly(
                DeskBookingRules.FLOOR_PLAN_CLOSED, DeskBookingRules.DESK_BOOKING_NOT_EMPLOYED,
                DeskBookingRules.DESK_INACTIVE, DeskBookingRules.DESK_ALREADY_BOOKED,
                DeskBookingRules.PERSON_ALREADY_BOOKED, DeskBookingRules.CAPACITY_REACHED);
    }

    @Test
    void cancelsTodayButNotThePast() {
        assertThatCode(() -> DeskBookingRules.validateCancellation(TODAY, TODAY, 0))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> DeskBookingRules.validateCancellation(TODAY.minusDays(1), TODAY,
                0))
                .isInstanceOfSatisfying(InvalidFloorPlanException.class, e ->
                        assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getErrorCode)
                                .containsExactly(DeskBookingRules.DATE_IN_PAST));
    }

    @Test
    void cancelsUntilTheCutoffBeforeTheBookingDate() {
        assertThatCode(() -> DeskBookingRules.validateCancellation(TODAY.plusDays(2), TODAY, 2))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> DeskBookingRules.validateCancellation(TODAY.plusDays(1), TODAY,
                2))
                .isInstanceOfSatisfying(InvalidFloorPlanException.class, e ->
                        assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getErrorCode)
                                .containsExactly(DeskBookingRules.CANCELLATION_CUTOFF_PASSED));
    }
}
