package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Desk booking reads that run without a signed-in person, for the calendar feeds and the
 * scheduled reminders. Callers are responsible for exposing them safely.
 */
public interface DeskBookingSystemService {
    /**
     * The bookings from today on of the person whose calendar feed has the token, across
     * organizations, ordered by date.
     *
     * @throws DataNotFoundException
     *         if no feed has the token
     */
    List<DeskBookingDTO> readFeedBookings(String token) throws DataNotFoundException;

    /**
     * The bookings on the date whose reminder has not been claimed yet, and marks them as
     * claimed. Bookings locked by a parallel claim are skipped, so every reminder is claimed
     * once; the claim is rolled back with the transaction.
     */
    List<DeskBookingDTO> claimReminders(LocalDate date);
}
