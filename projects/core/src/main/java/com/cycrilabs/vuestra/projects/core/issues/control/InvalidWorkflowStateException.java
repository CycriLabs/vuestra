package com.cycrilabs.vuestra.projects.core.issues.control;

/**
 * An issue cannot be moved to the requested state of its project's workflow.
 */
class InvalidWorkflowStateException extends RuntimeException {
    InvalidWorkflowStateException(final String message) {
        super(message);
    }
}
