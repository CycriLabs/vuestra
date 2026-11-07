package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingSettingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlanClosuresRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;

/**
 * The desk booking settings of organizations and the policies that apply to a booking.
 */
@RequiredArgsConstructor
@RequestScoped
public class DeskBookingPolicies {
    private final DeskBookingSettingsRepository deskBookingSettingsRepository;
    private final DeskBookingsRepository deskBookingsRepository;
    private final FloorPlanClosuresRepository floorPlanClosuresRepository;
    private final DeskBookingConfig deskBookingConfig;

    /**
     * The stored settings of the organization, or new ones with the defaults.
     */
    public DeskBookingSettings settingsOf(@NotNull final UUID organizationId) {
        return deskBookingSettingsRepository.findByOrganizationId(organizationId)
                .orElseGet(() -> {
                    final DeskBookingSettings settings = new DeskBookingSettings();
                    settings.setWindowDays(deskBookingConfig.windowDays());
                    settings.setSeriesHorizonDays(deskBookingConfig.seriesHorizonDays());
                    return settings;
                });
    }

    /**
     * The policies of the floor plan and the organization for a booking on the date.
     *
     * @param upcomingBookings
     *         how many bookings from today on the person has in the organization
     */
    public DeskBookingRules.Policy policy(@NotNull final FloorPlan floorPlan,
            @NotNull final LocalDate date, @NotNull final DeskBookingSettings settings,
            final long upcomingBookings) {
        final Integer capacity = capacity(floorPlan);
        return new DeskBookingRules.Policy(floorPlan.getBookableWeekdays(),
                closures(floorPlan, date, date), capacity,
                capacity == null ? Map.of()
                        : deskBookingsRepository.countByFloorPlanAndDatePerSlot(
                                floorPlan.getId(), date),
                settings.getMaxUpcomingBookings(), upcomingBookings);
    }

    /**
     * The closures of the floor plan that overlap the date range.
     */
    public List<DeskBookingRules.Closure> closures(@NotNull final FloorPlan floorPlan,
            @NotNull final LocalDate from, @NotNull final LocalDate until) {
        return floorPlanClosuresRepository.findOverlapping(List.of(floorPlan.getId()), from,
                        until).stream()
                .map(closure -> new DeskBookingRules.Closure(closure.getFrom(), closure.getUntil(),
                        closure.getReason()))
                .toList();
    }

    /**
     * How many desks of the floor plan can be booked per half day, or {@code null} for no cap.
     */
    public static Integer capacity(@NotNull final FloorPlan floorPlan) {
        if (floorPlan.getCapacityPercent() >= DeskBookingCapacity.NO_CAP) {
            return null;
        }
        return Integer.valueOf(DeskBookingCapacity.capacity(
                (int) floorPlan.getDesks().stream().filter(Desk::isActive).count(),
                floorPlan.getCapacityPercent()));
    }
}
