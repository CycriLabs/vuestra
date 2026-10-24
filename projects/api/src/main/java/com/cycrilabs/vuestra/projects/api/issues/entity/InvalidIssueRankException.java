package com.cycrilabs.vuestra.projects.api.issues.entity;

/**
 * Exception thrown when an issue cannot be ranked as requested, e.g. relative to an unknown issue.
 */
public class InvalidIssueRankException extends RuntimeException {
    public InvalidIssueRankException(final String message) {
        super(message);
    }
}
