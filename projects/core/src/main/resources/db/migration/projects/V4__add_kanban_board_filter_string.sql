-- Board-level issue filter of Kanban boards (com.cycrilabs.vuestra.projects.core.kanban).

-- com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard#filterString; NULL means the
-- board shows all issues of its project.
ALTER TABLE kanban_board
    ADD COLUMN filter_string VARCHAR(32600);
