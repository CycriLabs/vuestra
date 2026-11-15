package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.DeskBookingRemindersDTO;

/**
 * Reminds the bookers of the desks booked for tomorrow. Called once a day, e.g. by a batch job;
 * it needs no user.
 */
public interface DeskBookingRemindersService {
    /**
     * Notifies the bookers of the desks booked for tomorrow, "tomorrow" being taken in the
     * configured time zone. Claiming the bookings and enqueueing the notifications run in one
     * transaction, and parallel claims skip locked bookings, so each reminder is enqueued once,
     * also with several instances or calls.
     */
    DeskBookingRemindersDTO remind();
}
