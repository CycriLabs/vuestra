-- Desk booking settings of organizations and floor plans
-- (com.cycrilabs.vuestra.persons.core.floorplans).

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings
-- At most one row per organization; organizations without a row use the defaults of
-- DeskBookingSettings, where the booking window defaults to
-- vuestra.persons.desk-booking.window-days.
CREATE TABLE desk_booking_settings
(
    -- BaseEntity
    id                       UUID    NOT NULL,
    creator                  VARCHAR(255),
    created                  TIMESTAMP(6),
    updated                  TIMESTAMP(6),
    -- DeskBookingSettings
    organization_id          UUID    NOT NULL,
    window_days              INTEGER NOT NULL,
    max_upcoming_bookings    INTEGER NOT NULL DEFAULT 0,
    cancellation_cutoff_days INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT pk_desk_booking_settings PRIMARY KEY (id),
    CONSTRAINT uk_desk_booking_settings_organization UNIQUE (organization_id),
    CONSTRAINT fk_desk_booking_settings_organization FOREIGN KEY (organization_id)
        REFERENCES person (id)
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan
-- 'bookable_weekdays' holds the names of java.time.DayOfWeek, separated by commas.
-- A capacity of 100 percent means that the plan has no cap.
ALTER TABLE floor_plan
    ADD COLUMN bookable_weekdays VARCHAR(255) NOT NULL
        DEFAULT 'MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY',
    ADD COLUMN capacity_percent  INTEGER      NOT NULL DEFAULT 100,
    ADD CONSTRAINT ck_floor_plan_capacity_percent CHECK (capacity_percent BETWEEN 1 AND 100);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure
-- Days on which a floor plan cannot be booked, 'from_date' and 'until_date' inclusive.
CREATE TABLE floor_plan_closure
(
    -- BaseEntity
    id            UUID         NOT NULL,
    creator       VARCHAR(255),
    created       TIMESTAMP(6),
    updated       TIMESTAMP(6),
    -- FloorPlanClosure
    floor_plan_id UUID         NOT NULL,
    from_date     DATE         NOT NULL,
    until_date    DATE         NOT NULL,
    reason        VARCHAR(255),

    CONSTRAINT pk_floor_plan_closure PRIMARY KEY (id),
    CONSTRAINT ck_floor_plan_closure_range CHECK (from_date <= until_date),
    CONSTRAINT fk_floor_plan_closure_floor_plan FOREIGN KEY (floor_plan_id)
        REFERENCES floor_plan (id) ON DELETE CASCADE
);

CREATE INDEX idx_floor_plan_closure_floor_plan_id
    ON floor_plan_closure (floor_plan_id, until_date);
