-- Parking spaces and meeting rooms as types of desks
-- (com.cycrilabs.vuestra.persons.core.floorplans).

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk
-- The type and the seats of a meeting room, synced from 'data.desk.type' and
-- 'data.desk.capacity' of the marker.
ALTER TABLE desk
    ADD COLUMN type     VARCHAR(50) NOT NULL DEFAULT 'DESK',
    ADD COLUMN capacity INTEGER;

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings
-- The upcoming-booking limit of parking spaces; max_upcoming_bookings counts desks only.
ALTER TABLE desk_booking_settings
    ADD COLUMN max_upcoming_parking_bookings INTEGER NOT NULL DEFAULT 0;
