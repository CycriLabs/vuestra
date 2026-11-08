package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Rules for booking and cancelling desks. Bookings are made for a slot of a day; overlapping
 * slots (see {@link DeskBookingSlot#overlaps}) cannot be booked twice, neither for the same desk
 * nor by the same person. The policies of the organization and the floor plan limit when and
 * how much can be booked.
 */
public final class DeskBookingRules {
    public static final String DESK_BOOKING_NOT_EMPLOYED = "DESK_BOOKING_NOT_EMPLOYED";
    public static final String DESK_ALREADY_BOOKED = "DESK_ALREADY_BOOKED";
    public static final String PERSON_ALREADY_BOOKED = "PERSON_ALREADY_BOOKED";
    public static final String DESK_INACTIVE = "DESK_INACTIVE";
    public static final String DATE_IN_PAST = "DATE_IN_PAST";
    public static final String OUTSIDE_BOOKING_WINDOW = "OUTSIDE_BOOKING_WINDOW";
    public static final String WEEKDAY_NOT_BOOKABLE = "WEEKDAY_NOT_BOOKABLE";
    public static final String FLOOR_PLAN_CLOSED = "FLOOR_PLAN_CLOSED";
    public static final String CAPACITY_REACHED = "CAPACITY_REACHED";
    public static final String MAX_UPCOMING_BOOKINGS_REACHED = "MAX_UPCOMING_BOOKINGS_REACHED";
    public static final String CANCELLATION_CUTOFF_PASSED = "CANCELLATION_CUTOFF_PASSED";
    public static final String DESK_BOOKING_NOT_UPCOMING = "DESK_BOOKING_NOT_UPCOMING";

    private DeskBookingRules() {
    }

    /**
     * What a booking is checked against.
     *
     * @param windowDays
     *         how many days ahead of today desks can be booked
     * @param employed
     *         whether the person is employed by the organization on the booking date
     * @param deskSlots
     *         slots the desk is booked for on the booking date
     * @param personSlots
     *         slots the person has booked any desk of the same type for on the booking date; a
     *         person may book a desk and a parking space for the same time
     * @param policy
     *         policies of the floor plan and the organization
     * @param onBehalf
     *         whether an admin books for someone else, which is not limited by the booking window
     *         and the upcoming-booking limit
     */
    public record Context(LocalDate today, int windowDays, boolean deskActive, boolean employed,
                          Collection<DeskBookingSlot> deskSlots,
                          Collection<DeskBookingSlot> personSlots, Policy policy,
                          boolean onBehalf) {
    }

    /**
     * Policies of the floor plan and the organization.
     *
     * @param bookableWeekdays
     *         weekdays on which desks of the floor plan can be booked
     * @param closures
     *         closures of the floor plan that cover the booking date
     * @param capacity
     *         how many desks of the floor plan can be booked per half day, or {@code null} for no
     *         cap
     * @param planBookings
     *         number of bookings of the floor plan on the booking date per slot
     * @param maxUpcomingBookings
     *         how many bookings from today on a person may have in the organization; 0 is
     *         unlimited
     * @param upcomingBookings
     *         how many bookings from today on the person has in the organization
     */
    public record Policy(Set<DayOfWeek> bookableWeekdays, List<Closure> closures,
                         Integer capacity, Map<DeskBookingSlot, Long> planBookings,
                         int maxUpcomingBookings, long upcomingBookings) {
        /**
         * No restrictions: every weekday, no closures, no cap and no limit.
         */
        public static final Policy NONE = new Policy(EnumSet.allOf(DayOfWeek.class), List.of(),
                null, Map.of(), 0, 0);
    }

    /**
     * A closure of a floor plan, both dates inclusive.
     */
    public record Closure(LocalDate from, LocalDate until, String reason) {
    }

    /**
     * Checks a booking of a desk for the slot of the date.
     *
     * @throws InvalidFloorPlanException
     *         with all violated rules
     */
    public static void validateBooking(@NotNull final LocalDate date,
            @NotNull final DeskBookingSlot slot, @NotNull final Context context) {
        final List<APIErrorDetailDTO> errors = violations(date, slot, context);
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
    }

    /**
     * The rules a booking of a desk for the slot of the date violates, like
     * {@link #validateBooking}; empty if the booking is allowed.
     */
    public static List<APIErrorDetailDTO> violations(@NotNull final LocalDate date,
            @NotNull final DeskBookingSlot slot, @NotNull final Context context) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        final Policy policy = context.policy();
        if (date.isBefore(context.today())) {
            errors.add(error(DATE_IN_PAST, "date", "Desks cannot be booked in the past.", date));
        } else if (!context.onBehalf()
                && date.isAfter(context.today().plusDays(context.windowDays()))) {
            errors.add(error(OUTSIDE_BOOKING_WINDOW, "date", MessageFormat.format(
                    "Desks can be booked at most {0} days ahead.", context.windowDays()), date));
        }
        if (!policy.bookableWeekdays().contains(date.getDayOfWeek())) {
            errors.add(error(WEEKDAY_NOT_BOOKABLE, "date", MessageFormat.format(
                    "Desks of this floor plan cannot be booked on {0}.",
                    date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH)), date));
        }
        closure(policy, date).ifPresent(closure -> errors.add(error(FLOOR_PLAN_CLOSED, "date",
                closure.reason() == null
                        ? MessageFormat.format("The floor plan is closed on {0}.", date)
                        : MessageFormat.format("The floor plan is closed on {0}: {1}", date,
                                closure.reason()), date)));
        if (!context.employed()) {
            errors.add(error(DESK_BOOKING_NOT_EMPLOYED, "date",
                    context.onBehalf()
                            ? "The person is not employed by the organization on this date."
                            : "You are not employed by the organization on this date.", date));
        }
        if (!context.deskActive()) {
            errors.add(error(DESK_INACTIVE, "deskId", "The desk cannot be booked currently.",
                    null));
        }
        if (context.deskSlots().stream().anyMatch(slot::overlaps)) {
            errors.add(error(DESK_ALREADY_BOOKED, "slot", MessageFormat.format(
                    "The desk is already booked on {0} for this time.", date), slot));
        }
        if (context.personSlots().stream().anyMatch(slot::overlaps)) {
            errors.add(error(PERSON_ALREADY_BOOKED, "slot", MessageFormat.format(
                    context.onBehalf()
                            ? "The person has already booked a desk on {0} for this time."
                            : "You have already booked a desk on {0} for this time.", date),
                    slot));
        }
        if (policy.capacity() != null && !DeskBookingCapacity.hasRoom(slot,
                policy.capacity().intValue(), policy.planBookings())) {
            errors.add(error(CAPACITY_REACHED, "slot", MessageFormat.format(
                    "At most {0} desks of this floor plan can be booked at the same time.",
                    policy.capacity()), slot));
        }
        if (!context.onBehalf() && policy.maxUpcomingBookings() > 0
                && policy.upcomingBookings() >= policy.maxUpcomingBookings()) {
            errors.add(error(MAX_UPCOMING_BOOKINGS_REACHED, "date", MessageFormat.format(
                    "At most {0} upcoming bookings are allowed.",
                    policy.maxUpcomingBookings()), null));
        }
        return errors;
    }

    /**
     * Checks cancelling a booking of the date; today's bookings can still be cancelled unless a
     * cutoff applies.
     *
     * @param cutoffDays
     *         how many days before the date the booking can be cancelled at the latest; 0 allows
     *         cancelling on the day itself
     * @throws InvalidFloorPlanException
     *         if the booking is in the past or the cutoff has passed
     */
    public static void validateCancellation(@NotNull final LocalDate date,
            @NotNull final LocalDate today, final int cutoffDays) {
        if (date.isBefore(today)) {
            throw new InvalidFloorPlanException(List.of(error(DATE_IN_PAST, "date",
                    "Past bookings cannot be cancelled.", date)));
        }
        if (today.plusDays(cutoffDays).isAfter(date)) {
            throw new InvalidFloorPlanException(List.of(error(CANCELLATION_CUTOFF_PASSED, "date",
                    MessageFormat.format("Bookings can be cancelled at the latest {0} days "
                            + "before the booking date.", cutoffDays), date)));
        }
    }

    private static Optional<Closure> closure(final Policy policy, final LocalDate date) {
        return policy.closures().stream()
                .filter(closure -> !date.isBefore(closure.from())
                        && !date.isAfter(closure.until()))
                .findFirst();
    }

    private static APIErrorDetailDTO error(final String errorCode, final String source,
            final String detail, final Object value) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source(source)
                .detail(detail)
                .value(value)
                .build();
    }
}
