package com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface CalendarFeedQueryService {
    /**
     * Whether the current person has a calendar feed, and since when; without token.
     */
    CalendarFeedDTO readMine();

    /**
     * The calendar feed with the token as iCalendar text: all bookings from today on of the
     * person, across organizations. Runs without a signed-in person.
     *
     * @throws DataNotFoundException
     *         if no feed has the token
     */
    String readFeed(String token) throws DataNotFoundException;
}
