package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.AFTERNOON;
import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.FULL_DAY;
import static com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot.MORNING;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.core.floorplans.control.DeskBookingRules.Context;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class DeskBookingRulesTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 20);

    private static Context context(final List<DeskBookingSlot> deskSlots,
            final List<DeskBookingSlot> personSlots) {
        return new Context(TODAY, 14, true, true, deskSlots, personSlots);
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
        final Context context = new Context(TODAY, 14, false, false, List.of(), List.of());

        assertThat(errorCodes(TODAY, MORNING, context)).containsExactly(
                DeskBookingRules.DESK_BOOKING_NOT_EMPLOYED, DeskBookingRules.DESK_INACTIVE);
    }

    @Test
    void cancelsTodayButNotThePast() {
        assertThatCode(() -> DeskBookingRules.validateCancellation(TODAY, TODAY))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> DeskBookingRules.validateCancellation(TODAY.minusDays(1), TODAY))
                .isInstanceOfSatisfying(InvalidFloorPlanException.class, e ->
                        assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getErrorCode)
                                .containsExactly(DeskBookingRules.DATE_IN_PAST));
    }
}
