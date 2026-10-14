-- Tables for the Kanban boards of projects (com.cycrilabs.vuestra.projects.core.kanban).

-- com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard
CREATE TABLE kanban_board
(
    -- BaseEntity
    id          UUID           NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- KanbanBoard
    name        VARCHAR(255)   NOT NULL,
    description VARCHAR(32600),
    deleted     BOOLEAN        NOT NULL DEFAULT FALSE,
    project_id  UUID           NOT NULL,
    workflow_id UUID           NOT NULL,

    CONSTRAINT pk_kanban_board PRIMARY KEY (id),
    CONSTRAINT fk_project FOREIGN KEY (project_id) REFERENCES project (id),
    CONSTRAINT fk_workflow FOREIGN KEY (workflow_id) REFERENCES workflow (id)
);

-- KanbanBoard#visibleStateIds; no rows means all workflow states are visible.
CREATE TABLE kanban_board_visible_state
(
    kanban_board_id   UUID NOT NULL,
    workflow_state_id UUID NOT NULL,

    CONSTRAINT pk_kanban_board_visible_state PRIMARY KEY (kanban_board_id, workflow_state_id),
    CONSTRAINT fk_kanban_board FOREIGN KEY (kanban_board_id) REFERENCES kanban_board (id),
    CONSTRAINT fk_workflow_state FOREIGN KEY (workflow_state_id) REFERENCES workflow_state (id)
);

-- com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane
CREATE TABLE kanban_board_swimlane
(
    -- BaseEntity
    id              UUID           NOT NULL,
    creator         VARCHAR(255),
    created         TIMESTAMP(6),
    updated         TIMESTAMP(6),
    -- KanbanBoardSwimlane
    name            VARCHAR(255)   NOT NULL,
    filter_string   VARCHAR(32600) NOT NULL,
    position        INTEGER,
    kanban_board_id UUID           NOT NULL,

    CONSTRAINT pk_kanban_board_swimlane PRIMARY KEY (id),
    CONSTRAINT fk_kanban_board FOREIGN KEY (kanban_board_id) REFERENCES kanban_board (id)
);

-- Supports KanbanBoardsRepository#findByFilter/#countByFilter.
CREATE INDEX idx_kanban_board_project_id
    ON kanban_board (project_id);
CREATE INDEX idx_kanban_board_workflow_id
    ON kanban_board (workflow_id);
CREATE INDEX idx_kanban_board_visible_state_workflow_state_id
    ON kanban_board_visible_state (workflow_state_id);
CREATE INDEX idx_kanban_board_swimlane_kanban_board_id
    ON kanban_board_swimlane (kanban_board_id);
