-- The person who made a desk booking (com.cycrilabs.vuestra.persons.core.floorplans.entity
-- .DeskBooking): the booker themselves, or an admin of the organization booking on their behalf.
-- Existing bookings were all made by their booker.
ALTER TABLE desk_booking
    ADD COLUMN created_by_id UUID;

UPDATE desk_booking
SET created_by_id = person_id;

ALTER TABLE desk_booking
    ALTER COLUMN created_by_id SET NOT NULL,
    ADD CONSTRAINT fk_desk_booking_created_by FOREIGN KEY (created_by_id) REFERENCES person (id);
