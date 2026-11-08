package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingSettingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.DeskBookingsRepository;
import com.cycrilabs.vuestra.persons.core.floorplans.boundary.FloorPlanClosuresRepository;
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
     * The policies of the floor plan and the organization for a booking of a desk of the type on
     * the date.
     *
     * @param upcomingBookings
     *         how many bookings of desks of the type from today on the person has in the
     *         organization
     */
    public DeskBookingRules.Policy policy(@NotNull final FloorPlan floorPlan,
            @NotNull final LocalDate date, @NotNull final DeskBookingSettings settings,
            final long upcomingBookings, @NotNull final DeskType type) {
        final Integer capacity = capacity(floorPlan, type);
        return new DeskBookingRules.Policy(floorPlan.getBookableWeekdays(),
                closures(floorPlan, date, date), capacity,
                capacity == null ? Map.of()
                        : deskBookingsRepository.countByFloorPlanAndDatePerSlot(
                                floorPlan.getId(), date, type),
                maxUpcomingBookings(settings, type), upcomingBookings);
    }

    /**
     * How many bookings of desks of the type from today on a person may have in the
     * organization; 0 is unlimited. Meeting rooms are not limited.
     */
    public static int maxUpcomingBookings(@NotNull final DeskBookingSettings settings,
            @NotNull final DeskType type) {
        return switch (type) {
            case DESK -> settings.getMaxUpcomingBookings();
            case PARKING_SPACE -> settings.getMaxUpcomingParkingBookings();
            case MEETING_ROOM -> 0;
        };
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
     * How many desks of the type of the floor plan can be booked per half day, or {@code null}
     * for no cap; meeting rooms have no cap.
     */
    public static Integer capacity(@NotNull final FloorPlan floorPlan,
            @NotNull final DeskType type) {
        if (floorPlan.getCapacityPercent() >= DeskBookingCapacity.NO_CAP
                || type == DeskType.MEETING_ROOM) {
            return null;
        }
        return Integer.valueOf(DeskBookingCapacity.capacity(activeDesks(floorPlan, type),
                floorPlan.getCapacityPercent()));
    }

    /**
     * Number of active desks of the type of the floor plan.
     */
    public static int activeDesks(@NotNull final FloorPlan floorPlan,
            @NotNull final DeskType type) {
        return (int) floorPlan.getDesks().stream()
                .filter(desk -> desk.isActive() && desk.getType() == type)
                .count();
    }
}
