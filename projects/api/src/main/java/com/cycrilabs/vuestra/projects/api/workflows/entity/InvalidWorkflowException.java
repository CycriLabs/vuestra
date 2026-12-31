package com.cycrilabs.vuestra.projects.api.workflows.entity;

/**
 * Exception thrown when the states or transitions of a workflow violate a domain rule.
 */
public class InvalidWorkflowException extends RuntimeException {
    public InvalidWorkflowException(final String message) {
        super(message);
    }
}
