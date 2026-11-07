-- Teams of employees of an organization
-- (com.cycrilabs.vuestra.persons.core.organizations).

-- com.cycrilabs.vuestra.persons.core.organizations.entity.Team
-- Names are unique per organization, ignoring case.
CREATE TABLE team
(
    -- BaseEntity
    id              UUID         NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- Team
    organization_id UUID         NOT NULL,
    name            VARCHAR(100) NOT NULL,
    description     VARCHAR(255),

    CONSTRAINT pk_team PRIMARY KEY (id),
    CONSTRAINT fk_team_organization FOREIGN KEY (organization_id) REFERENCES person (id)
);

CREATE UNIQUE INDEX uk_team_organization_name
    ON team (organization_id, LOWER(name));

-- Team.members: memberships belong to the employment and end with it.
CREATE TABLE team_member
(
    team_id       UUID NOT NULL,
    employment_id UUID NOT NULL,

    CONSTRAINT pk_team_member PRIMARY KEY (team_id, employment_id),
    CONSTRAINT fk_team_member_team FOREIGN KEY (team_id)
        REFERENCES team (id) ON DELETE CASCADE,
    CONSTRAINT fk_team_member_employment FOREIGN KEY (employment_id)
        REFERENCES employment (id) ON DELETE CASCADE
);

CREATE INDEX idx_team_member_employment_id
    ON team_member (employment_id);
