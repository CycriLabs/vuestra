package com.cycrilabs.vuestra.projects.api.kanban.entity;

/**
 * Exception thrown when a Kanban board configuration violates a domain rule.
 */
public class InvalidKanbanBoardException extends RuntimeException {
    public InvalidKanbanBoardException(final String message) {
        super(message);
    }
}
