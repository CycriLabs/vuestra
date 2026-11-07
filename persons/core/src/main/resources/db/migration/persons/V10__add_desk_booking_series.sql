-- Recurring desk bookings (com.cycrilabs.vuestra.persons.core.floorplans).

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSeries
-- The occurrences are regular desk bookings that reference their series. 'weekdays' holds the
-- names of java.time.DayOfWeek, separated by commas, for weekly series.
CREATE TABLE desk_booking_series
(
    -- BaseEntity
    id             UUID        NOT NULL,
    creator        VARCHAR(255),
    created        TIMESTAMP(6),
    updated        TIMESTAMP(6),
    -- DeskBookingSeries
    desk_id        UUID        NOT NULL,
    person_id      UUID        NOT NULL,
    created_by_id  UUID        NOT NULL,
    slot           VARCHAR(20) NOT NULL,
    start_date     DATE        NOT NULL,
    end_date       DATE        NOT NULL,
    frequency      VARCHAR(20) NOT NULL,
    interval_count INTEGER     NOT NULL,
    weekdays       VARCHAR(255),
    sequence       INTEGER     NOT NULL DEFAULT 0,

    CONSTRAINT pk_desk_booking_series PRIMARY KEY (id),
    CONSTRAINT ck_desk_booking_series_range CHECK (start_date <= end_date),
    CONSTRAINT ck_desk_booking_series_interval CHECK (interval_count >= 1),
    CONSTRAINT fk_desk_booking_series_desk FOREIGN KEY (desk_id)
        REFERENCES desk (id) ON DELETE CASCADE,
    CONSTRAINT fk_desk_booking_series_person FOREIGN KEY (person_id) REFERENCES person (id),
    CONSTRAINT fk_desk_booking_series_created_by FOREIGN KEY (created_by_id)
        REFERENCES person (id)
);

CREATE INDEX idx_desk_booking_series_person_id
    ON desk_booking_series (person_id);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking
ALTER TABLE desk_booking
    ADD COLUMN series_id UUID,
    ADD CONSTRAINT fk_desk_booking_series FOREIGN KEY (series_id)
        REFERENCES desk_booking_series (id) ON DELETE SET NULL;

CREATE INDEX idx_desk_booking_series_id
    ON desk_booking (series_id, booking_date);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings
ALTER TABLE desk_booking_settings
    ADD COLUMN recurring_bookings_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN series_horizon_days        INTEGER NOT NULL DEFAULT 90;
