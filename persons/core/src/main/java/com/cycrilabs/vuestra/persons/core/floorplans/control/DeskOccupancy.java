package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.OccupancyDayDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.WeekdayBookingsDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingCount;

/**
 * Booked against bookable desk slots per day and floor plan: a half day is one slot, a full day
 * two. The capacity cap is not applied, so the occupancy shows the use of the desks themselves.
 */
public final class DeskOccupancy {
    private static final int SLOTS_PER_DAY = 2;

    private DeskOccupancy() {
    }

    /**
     * A floor plan with what decides its bookable slots.
     *
     * @param closures
     *         closed periods, inclusive
     */
    public record Plan(UUID id, String name, int activeDesks, Set<DayOfWeek> bookableWeekdays,
                       List<Closure> closures) {
    }

    public record Closure(LocalDate from, LocalDate until) {
        boolean contains(final LocalDate date) {
            return !date.isBefore(from) && !date.isAfter(until);
        }
    }

    /**
     * The desk slots a booking of the slot takes.
     */
    public static int slots(@NotNull final DeskBookingSlot slot) {
        return slot == DeskBookingSlot.FULL_DAY ? SLOTS_PER_DAY : 1;
    }

    public static long bookableSlots(@NotNull final Plan plan, @NotNull final LocalDate date) {
        if (!plan.bookableWeekdays().contains(date.getDayOfWeek())
                || plan.closures().stream().anyMatch(closure -> closure.contains(date))) {
            return 0;
        }
        return (long) plan.activeDesks() * SLOTS_PER_DAY;
    }

    /**
     * Every day of the range for every floor plan, in the order of the plans.
     */
    @NotNull
    public static List<OccupancyDayDTO> days(@NotNull final List<Plan> plans,
            @NotNull final List<DeskBookingCount> counts, @NotNull final LocalDate from,
            @NotNull final LocalDate to) {
        final Map<UUID, Map<LocalDate, Long>> booked = new HashMap<>();
        for (final DeskBookingCount count : counts) {
            booked.computeIfAbsent(count.floorPlanId(), id -> new HashMap<>())
                    .merge(count.date(), count.bookings() * slots(count.slot()), Long::sum);
        }
        final List<OccupancyDayDTO> days = new ArrayList<>();
        for (LocalDate date = from; !date.isAfter(to); date = date.plusDays(1)) {
            for (final Plan plan : plans) {
                days.add(new OccupancyDayDTO(date, plan.id(), plan.name(),
                        booked.getOrDefault(plan.id(), Map.of()).getOrDefault(date, 0L),
                        bookableSlots(plan, date)));
            }
        }
        return days;
    }

    /**
     * The days summed per day of the week, Monday first; weekdays outside the range have 0.
     */
    @NotNull
    public static List<WeekdayBookingsDTO> weekdays(@NotNull final List<OccupancyDayDTO> days) {
        final Map<DayOfWeek, long[]> sums = new EnumMap<>(DayOfWeek.class);
        for (final DayOfWeek weekday : DayOfWeek.values()) {
            sums.put(weekday, new long[2]);
        }
        for (final OccupancyDayDTO day : days) {
            final long[] sum = sums.get(day.date().getDayOfWeek());
            sum[0] += day.bookedSlots();
            sum[1] += day.bookableSlots();
        }
        return sums.entrySet().stream()
                .map(entry -> new WeekdayBookingsDTO(entry.getKey(), entry.getValue()[0],
                        entry.getValue()[1]))
                .toList();
    }
}
