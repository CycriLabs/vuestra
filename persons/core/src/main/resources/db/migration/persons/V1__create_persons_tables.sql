-- Tables for the persons domain (com.cycrilabs.vuestra.persons.core).
-- The schema is created and set as default by Flyway (quarkus.flyway.persons.schemas=persons).

-- com.cycrilabs.vuestra.persons.core.persons.entity.Address
CREATE TABLE address
(
    -- BaseEntity
    id           UUID NOT NULL,
    creator      VARCHAR(255),
    created      TIMESTAMP(6),
    updated      TIMESTAMP(6),
    -- Address
    country      VARCHAR(255),
    region       VARCHAR(255),
    zip_code     VARCHAR(255),
    city         VARCHAR(255),
    street       VARCHAR(255),
    house_number VARCHAR(255),

    CONSTRAINT pk_address PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.persons.core.persons.entity.Settings
CREATE TABLE settings
(
    -- BaseEntity
    id      UUID NOT NULL,
    creator VARCHAR(255),
    created TIMESTAMP(6),
    updated TIMESTAMP(6),
    -- Settings
    theme   VARCHAR(255),

    CONSTRAINT pk_settings PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.persons.core.persons.entity.Person
-- 'person_type' is mapped as an ordinal enum (PersonType), so it holds the enum position.
CREATE TABLE person
(
    -- BaseEntity
    id          UUID         NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Person
    person_type SMALLINT     NOT NULL,
    first_name  VARCHAR(255) NOT NULL,
    last_name   VARCHAR(255),
    email       VARCHAR(255) NOT NULL,
    address_id  UUID,
    settings_id UUID,

    CONSTRAINT pk_person PRIMARY KEY (id),
    CONSTRAINT uk_email UNIQUE (email),
    -- Address and settings are @OneToOne, so a person owns them exclusively.
    CONSTRAINT uk_person_address UNIQUE (address_id),
    CONSTRAINT uk_person_settings UNIQUE (settings_id)
);

-- com.cycrilabs.vuestra.persons.core.dashboards.entity.Dashboard
CREATE TABLE dashboard
(
    -- BaseEntity
    id          UUID         NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- Dashboard
    name        VARCHAR(255) NOT NULL,
    description VARCHAR(255),

    CONSTRAINT pk_dashboard PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.persons.core.dashboards.entity.Widget
CREATE TABLE widget
(
    -- BaseEntity
    id           UUID         NOT NULL,
    creator      VARCHAR(255),
    created      TIMESTAMP(6),
    updated      TIMESTAMP(6),
    -- Widget
    type         VARCHAR(255) NOT NULL,
    x            INTEGER      NOT NULL,
    y            INTEGER      NOT NULL,
    w            INTEGER      NOT NULL,
    h            INTEGER      NOT NULL,
    config       JSONB,
    dashboard_id UUID         NOT NULL,

    CONSTRAINT pk_widget PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan
CREATE TABLE floor_plan
(
    -- BaseEntity
    id                   UUID         NOT NULL,
    creator              VARCHAR(255),
    created              TIMESTAMP(6),
    updated              TIMESTAMP(6),
    -- FloorPlan
    office_name          VARCHAR(255) NOT NULL,
    building_reference   VARCHAR(255) NOT NULL,
    background_image_url VARCHAR(255),
    organization_id      UUID         NOT NULL,

    CONSTRAINT pk_floor_plan PRIMARY KEY (id)
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk
-- 'positionx'/'positiony' follow the physical naming strategy: a trailing capital letter does not
-- start a new word.
CREATE TABLE desk
(
    -- BaseEntity
    id            UUID         NOT NULL,
    creator       VARCHAR(255),
    created       TIMESTAMP(6),
    updated       TIMESTAMP(6),
    -- Desk
    desk_number   VARCHAR(255) NOT NULL,
    positionx     INTEGER      NOT NULL,
    positiony     INTEGER      NOT NULL,
    description   VARCHAR(255),
    floor_plan_id UUID         NOT NULL,

    CONSTRAINT pk_desk PRIMARY KEY (id),
    CONSTRAINT cuk_desk_number_floor_plan UNIQUE (desk_number, floor_plan_id)
);

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBooking
CREATE TABLE desk_booking
(
    -- BaseEntity
    id           UUID NOT NULL,
    creator      VARCHAR(255),
    created      TIMESTAMP(6),
    updated      TIMESTAMP(6),
    -- DeskBooking
    desk_id      UUID NOT NULL,
    user_id      UUID NOT NULL,
    booking_date DATE NOT NULL,

    CONSTRAINT pk_desk_booking PRIMARY KEY (id),
    CONSTRAINT uk_desk_booking_date UNIQUE (desk_id, booking_date)
);

-- Foreign keys; the names are the ones declared by the @ForeignKey annotations.
ALTER TABLE person
    ADD CONSTRAINT fk_person_address FOREIGN KEY (address_id) REFERENCES address (id);
ALTER TABLE person
    ADD CONSTRAINT fk_person_settings FOREIGN KEY (settings_id) REFERENCES settings (id);
ALTER TABLE widget
    ADD CONSTRAINT fk_dashboard FOREIGN KEY (dashboard_id) REFERENCES dashboard (id);
ALTER TABLE desk
    ADD CONSTRAINT fk_floorPlan FOREIGN KEY (floor_plan_id) REFERENCES floor_plan (id);
ALTER TABLE desk_booking
    ADD CONSTRAINT fk_desk FOREIGN KEY (desk_id) REFERENCES desk (id);

CREATE INDEX idx_widget_dashboard_id
    ON widget (dashboard_id);
CREATE INDEX idx_desk_floor_plan_id
    ON desk (floor_plan_id);
-- Bookings are queried per user and per date range.
CREATE INDEX idx_desk_booking_user_id
    ON desk_booking (user_id, booking_date);
CREATE INDEX idx_desk_booking_date
    ON desk_booking (booking_date);
