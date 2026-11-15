package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Result of reminding the bookers of the desks booked for a day.
 */
@Getter
@Setter
@NoArgsConstructor
public class DeskBookingRemindersDTO {
    /**
     * The day of the bookings.
     */
    private LocalDate date;
    /**
     * Number of bookings claimed for a reminder.
     */
    private int bookings;
    /**
     * Number of bookers notified.
     */
    private int reminded;
    /**
     * Bookings whose booker could not be notified, e.g. because the booker is gone; they are not
     * reminded again.
     */
    private List<Failure> failures = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Failure {
        private UUID bookingId;
        private String message;
    }
}
