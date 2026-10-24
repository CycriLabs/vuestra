-- Sprints of Scrum-enabled projects (com.cycrilabs.vuestra.projects.core.sprints).

-- com.cycrilabs.vuestra.projects.core.projects.entity.Project#scrumEnabled
ALTER TABLE project
    ADD COLUMN scrum_enabled BOOLEAN NOT NULL DEFAULT FALSE;

-- com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint
CREATE TABLE sprint
(
    -- BaseEntity
    id         UUID           NOT NULL,
    creator    VARCHAR(255),
    created    TIMESTAMP(6),
    updated    TIMESTAMP(6),
    -- Sprint
    name       VARCHAR(255)   NOT NULL,
    goal       VARCHAR(32600),
    start_date DATE,
    end_date   DATE,
    -- PLANNED, ACTIVE or COMPLETED
    state      VARCHAR(255)   NOT NULL,
    project_id UUID           NOT NULL,

    CONSTRAINT pk_sprint PRIMARY KEY (id),
    CONSTRAINT fk_project FOREIGN KEY (project_id) REFERENCES project (id)
);

CREATE INDEX idx_sprint_project_id
    ON sprint (project_id);
-- A project has at most one active sprint.
CREATE UNIQUE INDEX uk_sprint_active_per_project
    ON sprint (project_id)
    WHERE state = 'ACTIVE';
