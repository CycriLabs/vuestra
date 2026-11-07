-- Calendar feeds and reminders of desk bookings (com.cycrilabs.vuestra.persons.core.floorplans).

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.CalendarFeed
-- The personal calendar feed of a person; only the SHA-256 hash (hex) of its token is stored.
CREATE TABLE calendar_feed
(
    -- BaseEntity
    id         UUID        NOT NULL,
    creator    VARCHAR(255),
    created    TIMESTAMP(6),
    updated    TIMESTAMP(6),
    -- CalendarFeed
    person_id  UUID        NOT NULL,
    token_hash VARCHAR(64) NOT NULL,

    CONSTRAINT pk_calendar_feed PRIMARY KEY (id),
    CONSTRAINT uk_calendar_feed_person UNIQUE (person_id),
    CONSTRAINT uk_calendar_feed_token_hash UNIQUE (token_hash),
    CONSTRAINT fk_calendar_feed_person FOREIGN KEY (person_id)
        REFERENCES person (id) ON DELETE CASCADE
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking
-- When the reminder of the booking was claimed; moving a booking to another date clears it.
ALTER TABLE desk_booking
    ADD COLUMN reminded_at TIMESTAMP(6);

CREATE INDEX idx_desk_booking_reminder
    ON desk_booking (booking_date)
    WHERE reminded_at IS NULL;
