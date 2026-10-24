package com.cycrilabs.vuestra.projects.api.issues.entity;

import lombok.Getter;
import lombok.Setter;

/**
 * Moves an issue directly before or after another issue of the same project. Exactly one of
 * {@link #before} and {@link #after} must be set.
 */
@Getter
@Setter
public class RankIssueDTO {
    /**
     * Business ID of the issue to place the issue directly before.
     */
    private String before;
    /**
     * Business ID of the issue to place the issue directly after.
     */
    private String after;
}
