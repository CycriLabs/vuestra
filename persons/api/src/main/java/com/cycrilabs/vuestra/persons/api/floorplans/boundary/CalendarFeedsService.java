package com.cycrilabs.vuestra.persons.api.floorplans.boundary;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

/**
 * The personal calendar feed of the current person: a subscription URL with the desk bookings of
 * the person across organizations, secured by a random token.
 */
public interface CalendarFeedsService {
    /**
     * Whether the current person has a feed, and since when; without token.
     */
    CalendarFeedDTO readCalendarFeed();

    /**
     * Creates the feed of the current person, or replaces its token; the previous URL stops
     * working.
     *
     * @return the feed with its token, which is only returned here
     */
    CalendarFeedDTO regenerateCalendarFeed();

    /**
     * Deletes the feed of the current person; its URL stops working.
     */
    void revokeCalendarFeed();
}
