package com.cycrilabs.vuestra.projects.api.sprints.entity;

/**
 * Lifecycle state of a sprint: a sprint is planned, then started (active) and finally completed.
 * A project has at most one active sprint.
 */
public enum SprintState {
    PLANNED,
    ACTIVE,
    COMPLETED
}
