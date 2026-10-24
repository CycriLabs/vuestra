-- Floor plans of organizations with their editor layout, bookable desks linked to layout markers
-- and half-day desk bookings (com.cycrilabs.vuestra.persons.core.floorplans). The tables of V1
-- hold no data yet, so they are recreated instead of migrated.
DROP TABLE desk_booking;
DROP TABLE desk;
DROP TABLE floor_plan;

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan
-- 'layout' is the full vx-floor-editor FloorPlan JSON; 'version' is used for optimistic locking.
CREATE TABLE floor_plan
(
    -- BaseEntity
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- FloorPlan
    organization_id UUID         NOT NULL,
    name            VARCHAR(255) NOT NULL,
    building        VARCHAR(255) NOT NULL,
    layout          JSONB        NOT NULL,
    version         BIGINT       NOT NULL DEFAULT 0,

    CONSTRAINT pk_floor_plan PRIMARY KEY (id),
    CONSTRAINT fk_floor_plan_organization FOREIGN KEY (organization_id) REFERENCES person (id)
);

CREATE INDEX idx_floor_plan_organization_id
    ON floor_plan (organization_id);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk
-- A bookable desk is a marker of the layout; 'marker_id' and 'floor_id' refer to the marker and
-- its floor within the layout.
-- uk_desk_floor_plan_number is deferred to the end of the transaction, so that saving a layout
-- can swap the numbers of desks.
CREATE TABLE desk
(
    -- BaseEntity
    id            UUID         NOT NULL,
    creator       VARCHAR(255),
    created       TIMESTAMP(6),
    updated       TIMESTAMP(6),
    -- Desk
    floor_plan_id UUID         NOT NULL,
    marker_id     VARCHAR(255) NOT NULL,
    floor_id      VARCHAR(255) NOT NULL,
    desk_number   VARCHAR(255) NOT NULL,
    description   VARCHAR(255),
    active        BOOLEAN      NOT NULL DEFAULT TRUE,

    CONSTRAINT pk_desk PRIMARY KEY (id),
    CONSTRAINT uk_desk_floor_plan_number UNIQUE (floor_plan_id, desk_number)
        DEFERRABLE INITIALLY DEFERRED,
    CONSTRAINT uk_desk_floor_plan_marker UNIQUE (floor_plan_id, marker_id),
    CONSTRAINT fk_desk_floor_plan FOREIGN KEY (floor_plan_id) REFERENCES floor_plan (id)
        ON DELETE CASCADE
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking
-- 'slot' is mapped as a string enum (DeskBookingSlot). FULL_DAY overlaps MORNING and AFTERNOON;
-- the unique constraint only covers equal slots, overlaps are checked by the service.
CREATE TABLE desk_booking
(
    -- BaseEntity
    id           UUID         NOT NULL,
    creator      VARCHAR(255),
    created      TIMESTAMP(6),
    updated      TIMESTAMP(6),
    -- DeskBooking
    desk_id      UUID         NOT NULL,
    person_id    UUID         NOT NULL,
    booking_date DATE         NOT NULL,
    slot         VARCHAR(255) NOT NULL,

    CONSTRAINT pk_desk_booking PRIMARY KEY (id),
    CONSTRAINT uk_desk_booking_desk_date_slot UNIQUE (desk_id, booking_date, slot),
    CONSTRAINT fk_desk_booking_desk FOREIGN KEY (desk_id) REFERENCES desk (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_desk_booking_person FOREIGN KEY (person_id) REFERENCES person (id)
);

-- Bookings are queried per person and date range, and per date for the availability of a plan;
-- lookups per desk use uk_desk_booking_desk_date_slot.
CREATE INDEX idx_desk_booking_person_id
    ON desk_booking (person_id, booking_date);
CREATE INDEX idx_desk_booking_date
    ON desk_booking (booking_date);
