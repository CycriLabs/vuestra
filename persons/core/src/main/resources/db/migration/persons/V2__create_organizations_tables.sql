-- Organizations and their employees (com.cycrilabs.vuestra.persons.core.organizations).
-- Organizations are JURISTIC persons, employees NATURAL persons, related by employments.

-- com.cycrilabs.vuestra.persons.core.persons.entity.Person
-- Employees without a login and organizations do not need an email. Emails stay unique,
-- regardless of case.
ALTER TABLE person
    ALTER COLUMN email DROP NOT NULL;
ALTER TABLE person
    DROP CONSTRAINT uk_email;
CREATE UNIQUE INDEX uk_person_email
    ON person (LOWER(email))
    WHERE email IS NOT NULL;

-- 'status' is mapped as a string enum (PersonStatus).
ALTER TABLE person
    ADD COLUMN status VARCHAR(255) NOT NULL DEFAULT 'ACTIVE';

-- com.cycrilabs.vuestra.persons.core.organizations.entity.Employment
-- 'role' is mapped as a string enum (OrganizationRole); start and end date are inclusive.
CREATE TABLE employment
(
    -- BaseEntity
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- Employment
    organization_id UUID         NOT NULL,
    person_id       UUID         NOT NULL,
    role            VARCHAR(255) NOT NULL,
    job_title       VARCHAR(255),
    start_date      DATE,
    end_date        DATE,

    CONSTRAINT pk_employment PRIMARY KEY (id),
    CONSTRAINT uk_employment_organization_person UNIQUE (organization_id, person_id),
    CONSTRAINT fk_employment_organization FOREIGN KEY (organization_id) REFERENCES person (id),
    CONSTRAINT fk_employment_person FOREIGN KEY (person_id) REFERENCES person (id),
    CONSTRAINT ck_employment_dates CHECK (end_date >= start_date)
);

-- Supports EmploymentsRepository#findActiveByPerson; lookups by organization use
-- uk_employment_organization_person.
CREATE INDEX idx_employment_person_id
    ON employment (person_id);
