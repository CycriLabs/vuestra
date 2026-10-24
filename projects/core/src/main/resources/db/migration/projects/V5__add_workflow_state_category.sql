-- Category of workflow states (com.cycrilabs.vuestra.projects.core.workflows).

-- com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState#category, one of TODO,
-- IN_PROGRESS and DONE; existing states are to do.
ALTER TABLE workflow_state
    ADD COLUMN category VARCHAR(255) NOT NULL DEFAULT 'TODO';
