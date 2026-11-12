package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * Outcome of a change or deletion of several issues: the issues it succeeded for and the ones it
 * failed for, in the order of the request.
 */
@Getter
@Setter
public class BulkIssuesResultDTO {
    private List<UUID> succeeded = new ArrayList<>();
    private List<BulkIssueFailureDTO> failed = new ArrayList<>();
}
