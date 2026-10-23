package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Rules for booking and cancelling desks. Bookings are made for a slot of a day; overlapping
 * slots (see {@link DeskBookingSlot#overlaps}) cannot be booked twice, neither for the same desk
 * nor by the same person.
 */
public final class DeskBookingRules {
    public static final String DESK_BOOKING_NOT_EMPLOYED = "DESK_BOOKING_NOT_EMPLOYED";
    public static final String DESK_ALREADY_BOOKED = "DESK_ALREADY_BOOKED";
    public static final String PERSON_ALREADY_BOOKED = "PERSON_ALREADY_BOOKED";
    public static final String DESK_INACTIVE = "DESK_INACTIVE";
    public static final String DATE_IN_PAST = "DATE_IN_PAST";
    public static final String OUTSIDE_BOOKING_WINDOW = "OUTSIDE_BOOKING_WINDOW";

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
     *         slots the person has booked any desk for on the booking date
     */
    public record Context(LocalDate today, int windowDays, boolean deskActive, boolean employed,
                          Collection<DeskBookingSlot> deskSlots,
                          Collection<DeskBookingSlot> personSlots) {
    }

    /**
     * Checks a booking of a desk for the slot of the date.
     *
     * @throws InvalidFloorPlanException
     *         with all violated rules
     */
    public static void validateBooking(@NotNull final LocalDate date,
            @NotNull final DeskBookingSlot slot, @NotNull final Context context) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        if (date.isBefore(context.today())) {
            errors.add(error(DATE_IN_PAST, "date", "Desks cannot be booked in the past.", date));
        } else if (date.isAfter(context.today().plusDays(context.windowDays()))) {
            errors.add(error(OUTSIDE_BOOKING_WINDOW, "date", MessageFormat.format(
                    "Desks can be booked at most {0} days ahead.", context.windowDays()), date));
        }
        if (!context.employed()) {
            errors.add(error(DESK_BOOKING_NOT_EMPLOYED, "date",
                    "You are not employed by the organization on this date.", date));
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
                    "You have already booked a desk on {0} for this time.", date), slot));
        }
        if (!errors.isEmpty()) {
            throw new InvalidFloorPlanException(errors);
        }
    }

    /**
     * Checks cancelling a booking of the date; today's bookings can still be cancelled.
     *
     * @throws InvalidFloorPlanException
     *         if the booking is in the past
     */
    public static void validateCancellation(@NotNull final LocalDate date,
            @NotNull final LocalDate today) {
        if (date.isBefore(today)) {
            throw new InvalidFloorPlanException(List.of(error(DATE_IN_PAST, "date",
                    "Past bookings cannot be cancelled.", date)));
        }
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
