package com.cycrilabs.vuestra.persons.api.floorplans.entity;

import java.util.Map;
import java.util.UUID;

/**
 * A desk that can be booked for the searched date and slot, with its floor plan and floor.
 *
 * @param type
 *         what the desk is: a desk, a parking space or a meeting room
 * @param capacity
 *         seats of a meeting room; {@code null} for other types
 * @param properties
 *         values of the desk properties by key
 */
public record FreeDeskDTO(UUID floorPlanId, String floorPlanName, String building,
                          String floorId, String floorName, UUID deskId, String markerId,
                          String number, DeskType type, Integer capacity, String description,
                          Map<String, Object> properties) {
}
