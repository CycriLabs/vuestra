package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSlot;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.SlotCapacityDTO;

/**
 * Capacity of a floor plan per half day. The capacity is a share of the active desks, rounded
 * down but at least one desk; a share of 100 percent is no cap. A full-day booking takes a desk
 * in the morning and in the afternoon.
 */
public final class DeskBookingCapacity {
    public static final int NO_CAP = 100;

    private DeskBookingCapacity() {
    }

    /**
     * How many desks can be booked per half day.
     */
    public static int capacity(final int activeDesks, final int capacityPercent) {
        if (activeDesks <= 0) {
            return 0;
        }
        if (capacityPercent >= NO_CAP) {
            return activeDesks;
        }
        return Math.max(1, activeDesks * capacityPercent / 100);
    }

    /**
     * Capacity, booked and free desks for every slot.
     *
     * @param bookings
     *         number of bookings of the plan and day per slot
     */
    public static List<SlotCapacityDTO> perSlot(final int capacity,
            @NotNull final Map<DeskBookingSlot, Long> bookings) {
        return List.of(slotCapacity(DeskBookingSlot.FULL_DAY, capacity, bookings),
                slotCapacity(DeskBookingSlot.MORNING, capacity, bookings),
                slotCapacity(DeskBookingSlot.AFTERNOON, capacity, bookings));
    }

    /**
     * Whether one more booking of the slot fits the capacity.
     */
    public static boolean hasRoom(@NotNull final DeskBookingSlot slot, final int capacity,
            @NotNull final Map<DeskBookingSlot, Long> bookings) {
        return booked(slot, bookings) < capacity;
    }

    /**
     * Desks taken in the slot: a half day counts its own and the full-day bookings, a full day
     * the more booked half.
     */
    static int booked(final DeskBookingSlot slot, final Map<DeskBookingSlot, Long> bookings) {
        final long fullDay = bookings.getOrDefault(DeskBookingSlot.FULL_DAY, 0L);
        final long morning = fullDay + bookings.getOrDefault(DeskBookingSlot.MORNING, 0L);
        final long afternoon = fullDay + bookings.getOrDefault(DeskBookingSlot.AFTERNOON, 0L);
        final long booked = switch (slot) {
            case MORNING -> morning;
            case AFTERNOON -> afternoon;
            case FULL_DAY -> Math.max(morning, afternoon);
        };
        return Math.toIntExact(booked);
    }

    private static SlotCapacityDTO slotCapacity(final DeskBookingSlot slot, final int capacity,
            final Map<DeskBookingSlot, Long> bookings) {
        final int booked = booked(slot, bookings);
        return new SlotCapacityDTO(slot, capacity, booked, Math.max(0, capacity - booked));
    }
}
