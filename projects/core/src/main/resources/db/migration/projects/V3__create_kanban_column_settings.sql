-- Column settings of Kanban boards (com.cycrilabs.vuestra.projects.core.kanban).

-- com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardColumnSetting
-- KanbanBoard#columnSettings; no row for a state means its column has no settings.
CREATE TABLE kanban_board_column_setting
(
    kanban_board_id   UUID    NOT NULL,
    workflow_state_id UUID    NOT NULL,
    wip_limit         INTEGER,

    CONSTRAINT pk_kanban_board_column_setting PRIMARY KEY (kanban_board_id, workflow_state_id),
    CONSTRAINT fk_kanban_board FOREIGN KEY (kanban_board_id) REFERENCES kanban_board (id),
    CONSTRAINT fk_workflow_state FOREIGN KEY (workflow_state_id) REFERENCES workflow_state (id)
);

CREATE INDEX idx_kanban_board_column_setting_workflow_state_id
    ON kanban_board_column_setting (workflow_state_id);
