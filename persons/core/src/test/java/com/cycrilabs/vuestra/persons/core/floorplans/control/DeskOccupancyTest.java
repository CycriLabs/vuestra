package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDayDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.WeekdayBookingsDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingCount;

class DeskOccupancyTest {
    // a Monday
    private static final LocalDate MONDAY = LocalDate.of(2026, 11, 2);
    private static final UUID HQ = UUID.randomUUID();
    private static final UUID LAB = UUID.randomUUID();
    private static final EnumSet<DayOfWeek> WORKDAYS = EnumSet.range(DayOfWeek.MONDAY,
            DayOfWeek.FRIDAY);

    @Test
    void fullDaysTakeTwoSlotsAndHalfDaysOne() {
        assertThat(DeskOccupancy.slots(DeskBookingSlot.FULL_DAY)).isEqualTo(2);
        assertThat(DeskOccupancy.slots(DeskBookingSlot.MORNING)).isEqualTo(1);
        assertThat(DeskOccupancy.slots(DeskBookingSlot.AFTERNOON)).isEqualTo(1);
    }

    @Test
    void desksAreBookableOnBookableWeekdaysOutsideClosures() {
        final DeskOccupancy.Plan plan = new DeskOccupancy.Plan(HQ, "HQ", 10, WORKDAYS,
                List.of(new DeskOccupancy.Closure(MONDAY.plusDays(1), MONDAY.plusDays(2))));

        assertThat(DeskOccupancy.bookableSlots(plan, MONDAY)).isEqualTo(20);
        assertThat(DeskOccupancy.bookableSlots(plan, MONDAY.plusDays(1))).isZero();
        assertThat(DeskOccupancy.bookableSlots(plan, MONDAY.plusDays(2))).isZero();
        assertThat(DeskOccupancy.bookableSlots(plan, MONDAY.plusDays(3))).isEqualTo(20);
        assertThat(DeskOccupancy.bookableSlots(plan, MONDAY.plusDays(5))).isZero();
    }

    @Test
    void listsEveryDayOfEveryFloorPlanWithItsBookedSlots() {
        final List<DeskOccupancy.Plan> plans = List.of(
                new DeskOccupancy.Plan(HQ, "HQ", 4, WORKDAYS, List.of()),
                new DeskOccupancy.Plan(LAB, "Lab", 2, EnumSet.allOf(DayOfWeek.class), List.of()));
        final List<DeskBookingCount> counts = List.of(
                new DeskBookingCount(MONDAY, HQ, DeskBookingSlot.FULL_DAY, 2),
                new DeskBookingCount(MONDAY, HQ, DeskBookingSlot.MORNING, 1),
                new DeskBookingCount(MONDAY.plusDays(5), LAB, DeskBookingSlot.AFTERNOON, 1));

        final List<OccupancyDayDTO> days = DeskOccupancy.days(plans, counts, MONDAY,
                MONDAY.plusDays(6));

        assertThat(days).hasSize(14);
        assertThat(days).first().extracting(OccupancyDayDTO::floorPlanId,
                OccupancyDayDTO::bookedSlots, OccupancyDayDTO::bookableSlots)
                .containsExactly(HQ, 5L, 8L);
        assertThat(days.get(10)).extracting(OccupancyDayDTO::date, OccupancyDayDTO::floorPlanId,
                        OccupancyDayDTO::bookedSlots, OccupancyDayDTO::bookableSlots)
                .containsExactly(MONDAY.plusDays(5), HQ, 0L, 0L);
        assertThat(days.get(11)).extracting(OccupancyDayDTO::floorPlanId,
                OccupancyDayDTO::bookedSlots, OccupancyDayDTO::bookableSlots)
                .containsExactly(LAB, 1L, 4L);
    }

    @Test
    void countsQuarterHoursOfMeetingRooms() {
        final long perRoom = DeskOccupancy.quarterHours(LocalTime.of(8, 0), LocalTime.of(18, 0));
        final List<DeskOccupancy.Plan> plans = List.of(new DeskOccupancy.Plan(HQ, "HQ", 2,
                (int) perRoom, WORKDAYS, List.of()));

        final List<OccupancyDayDTO> days = DeskOccupancy.days(plans,
                Map.of(HQ, Map.of(MONDAY, DeskOccupancy.quarterHours(LocalTime.of(9, 0),
                        LocalTime.of(10, 30)))), MONDAY, MONDAY);

        assertThat(perRoom).isEqualTo(40);
        assertThat(days).singleElement()
                .extracting(OccupancyDayDTO::bookedSlots, OccupancyDayDTO::bookableSlots)
                .containsExactly(6L, 80L);
    }

    @Test
    void sumsTheDaysPerWeekday() {
        final List<OccupancyDayDTO> days = List.of(
                new OccupancyDayDTO(MONDAY, HQ, "HQ", 3, 8),
                new OccupancyDayDTO(MONDAY, LAB, "Lab", 1, 4),
                new OccupancyDayDTO(MONDAY.plusDays(7), HQ, "HQ", 2, 8),
                new OccupancyDayDTO(MONDAY.plusDays(1), HQ, "HQ", 4, 8));

        assertThat(DeskOccupancy.weekdays(days))
                .extracting(WeekdayBookingsDTO::weekday, WeekdayBookingsDTO::bookedSlots,
                        WeekdayBookingsDTO::bookableSlots)
                .startsWith(tuple(DayOfWeek.MONDAY, 6L, 20L), tuple(DayOfWeek.TUESDAY, 4L, 8L),
                        tuple(DayOfWeek.WEDNESDAY, 0L, 0L))
                .hasSize(7);
    }

    @Test
    void rejectsInvalidAndTooLongRanges() {
        DeskBookingAnalyticsServiceImpl.validateRange(MONDAY, MONDAY, 1);
        DeskBookingAnalyticsServiceImpl.validateRange(MONDAY, MONDAY.plusDays(92), 93);

        assertThatThrownBy(() -> DeskBookingAnalyticsServiceImpl.validateRange(MONDAY,
                MONDAY.minusDays(1), 93)).isInstanceOf(InvalidFloorPlanException.class);
        assertThatThrownBy(() -> DeskBookingAnalyticsServiceImpl.validateRange(MONDAY,
                MONDAY.plusDays(93), 93)).isInstanceOf(InvalidFloorPlanException.class);
    }
}
