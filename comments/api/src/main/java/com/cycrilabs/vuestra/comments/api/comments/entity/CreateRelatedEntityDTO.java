package com.cycrilabs.vuestra.comments.api.comments.entity;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO for creating a related entity link when creating a new comment.
 * The creator of the link is inherited from the parent comment's creator field.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateRelatedEntityDTO {
    /**
     * The business type of the related entity (e.g., "projects", "issues").
     */
    @NotNull
    private String businessType;
    /**
     * The business identifier of the related entity (e.g., project ID, issue ID).
     */
    @NotNull
    private String businessIdentifier;
}
