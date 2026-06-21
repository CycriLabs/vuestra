package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateIssueRelationshipDTO {
    /**
     * The type of relationship. The source issue is related to the target issue by this type.
     * The target issue is related to the source issue by the inverse of this type.
     */
    @NotNull
    private IssueRelationshipType type;

    /**
     * The internal UUID of the target issue. This is not the business ID. It allows to link issues
     * across different projects.
     */
    @NotNull
    private UUID targetIssueId;
}
