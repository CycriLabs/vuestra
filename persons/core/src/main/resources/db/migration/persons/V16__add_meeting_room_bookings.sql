-- Meeting room bookings with a time range, a title and attendees
-- (com.cycrilabs.vuestra.persons.core.floorplans).

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking
-- Meeting rooms are booked for a time range; their slot is derived from it. Several bookings of a
-- room per slot are possible, so the unique slot per desk and date only applies to bookings
-- without a time range.
ALTER TABLE desk_booking
    ADD COLUMN start_time TIME,
    ADD COLUMN end_time   TIME,
    ADD COLUMN title      VARCHAR(200),
    DROP CONSTRAINT uk_desk_booking_desk_date_slot;

CREATE UNIQUE INDEX uk_desk_booking_desk_date_slot
    ON desk_booking (desk_id, booking_date, slot)
    WHERE start_time IS NULL;
CREATE INDEX idx_desk_booking_room_date
    ON desk_booking (desk_id, booking_date)
    WHERE start_time IS NOT NULL;

-- DeskBooking.attendees: employees invited to a meeting room booking.
CREATE TABLE desk_booking_attendee
(
    booking_id UUID NOT NULL,
    person_id  UUID NOT NULL,

    CONSTRAINT pk_desk_booking_attendee PRIMARY KEY (booking_id, person_id),
    CONSTRAINT fk_desk_booking_attendee_booking FOREIGN KEY (booking_id)
        REFERENCES desk_booking (id) ON DELETE CASCADE,
    CONSTRAINT fk_desk_booking_attendee_person FOREIGN KEY (person_id)
        REFERENCES person (id) ON DELETE CASCADE
);

CREATE INDEX idx_desk_booking_attendee_person_id
    ON desk_booking_attendee (person_id);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan
-- Opening hours, in which meeting rooms of the plan can be booked.
ALTER TABLE floor_plan
    ADD COLUMN opens_at  TIME NOT NULL DEFAULT '07:00',
    ADD COLUMN closes_at TIME NOT NULL DEFAULT '20:00';

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings
ALTER TABLE desk_booking_settings
    ADD COLUMN room_max_duration_minutes INTEGER NOT NULL DEFAULT 240;
