package com.cycrilabs.vuestra.projects.api.workflows.entity;

/**
 * Category of a workflow state, telling whether the issues in the state are still to do, in
 * progress or done, independently of the names chosen for the states of a workflow. Sprint
 * completion and progress use it, e.g. issues in a {@link #DONE} state count as done.
 */
public enum WorkflowStateCategory {
    TODO,
    IN_PROGRESS,
    DONE
}
