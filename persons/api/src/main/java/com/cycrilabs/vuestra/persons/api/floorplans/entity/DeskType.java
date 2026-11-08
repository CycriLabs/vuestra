package com.cycrilabs.vuestra.persons.api.floorplans.entity;

/**
 * What a bookable resource of a floor plan is. All types share the booking model of desks:
 * desks and parking spaces are booked for a slot of a day, meeting rooms for a time range.
 */
public enum DeskType {
    DESK,
    PARKING_SPACE,
    MEETING_ROOM;

    /**
     * The properties of resources of this type.
     */
    public PropertyEntityType propertyEntityType() {
        return switch (this) {
            case DESK -> PropertyEntityType.DESK;
            case PARKING_SPACE -> PropertyEntityType.PARKING_SPACE;
            case MEETING_ROOM -> PropertyEntityType.MEETING_ROOM;
        };
    }
}
