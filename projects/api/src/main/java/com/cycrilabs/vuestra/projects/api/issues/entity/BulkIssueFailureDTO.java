package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Issue a change or deletion of several issues failed for.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BulkIssueFailureDTO {
    private UUID issueId;
    /**
     * Business ID of the issue, {@code null} if the issue does not exist.
     */
    private String businessId;
    private String reason;
}
