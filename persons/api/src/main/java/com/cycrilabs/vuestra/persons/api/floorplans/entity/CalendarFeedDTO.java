package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.time.Instant;

/**
 * The personal calendar feed of the current person.
 *
 * @param active
 *         whether the person has a feed
 * @param created
 *         when the current token was created, if the person has a feed
 * @param token
 *         the token of the feed; only returned right after creating it
 */
public record CalendarFeedDTO(boolean active, Instant created, String token) {
}
