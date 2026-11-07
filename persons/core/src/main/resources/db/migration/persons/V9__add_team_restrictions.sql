-- Restrictions of floor plans and desks to teams
-- (com.cycrilabs.vuestra.persons.core.floorplans). A team used by a restriction cannot be
-- deleted, so that deleting it never opens a restricted floor plan or desk.

-- com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan
-- Hidden floor plans are only shown to the members of their teams, and to admins and owners.
ALTER TABLE floor_plan
    ADD COLUMN hidden_from_others BOOLEAN NOT NULL DEFAULT FALSE;

-- FloorPlan.teams: without teams, the floor plan is open to all employees.
CREATE TABLE floor_plan_team
(
    floor_plan_id UUID NOT NULL,
    team_id       UUID NOT NULL,

    CONSTRAINT pk_floor_plan_team PRIMARY KEY (floor_plan_id, team_id),
    CONSTRAINT fk_floor_plan_team_floor_plan FOREIGN KEY (floor_plan_id)
        REFERENCES floor_plan (id) ON DELETE CASCADE,
    CONSTRAINT fk_floor_plan_team_team FOREIGN KEY (team_id) REFERENCES team (id)
);

CREATE INDEX idx_floor_plan_team_team_id
    ON floor_plan_team (team_id);

-- Desk.teams, synced from 'data.desk.teams' of the marker: without teams, the desk is open to
-- everyone who may book on its floor plan.
CREATE TABLE desk_team
(
    desk_id UUID NOT NULL,
    team_id UUID NOT NULL,

    CONSTRAINT pk_desk_team PRIMARY KEY (desk_id, team_id),
    CONSTRAINT fk_desk_team_desk FOREIGN KEY (desk_id) REFERENCES desk (id) ON DELETE CASCADE,
    CONSTRAINT fk_desk_team_team FOREIGN KEY (team_id) REFERENCES team (id)
);

CREATE INDEX idx_desk_team_team_id
    ON desk_team (team_id);
