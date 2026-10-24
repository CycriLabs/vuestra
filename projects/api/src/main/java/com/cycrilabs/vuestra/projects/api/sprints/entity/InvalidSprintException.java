package com.cycrilabs.vuestra.projects.api.sprints.entity;

/**
 * Exception thrown when a sprint or a change of a sprint violates a domain rule.
 */
public class InvalidSprintException extends RuntimeException {
    public InvalidSprintException(final String message) {
        super(message);
    }
}
