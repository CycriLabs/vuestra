package com.cycrilabs.vuestra.projects.api.issues.entity;

public enum IssueRelationshipType {
    /**
     * The source issue blocks the target issue
     */
    BLOCKS,

    /**
     * The source issue is blocked by the target issue
     */
    BLOCKED_BY;

    public IssueRelationshipType getInverse() {
        return switch (this) {
            case BLOCKS -> BLOCKED_BY;
            case BLOCKED_BY -> BLOCKS;
        };
    }
}
