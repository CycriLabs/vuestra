-- Revision of a desk booking (com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking),
-- incremented whenever the booking is changed; used as the sequence of calendar events.
ALTER TABLE desk_booking
    ADD COLUMN sequence INTEGER NOT NULL DEFAULT 0;
