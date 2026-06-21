package com.cycrilabs.vuestra.comments.api.comments.entity;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * DTO representing a related entity linked to a comment.
 * Related entities allow comments to be associated with multiple business entities,
 * enabling queries such as "all comments on issues belonging to project X".
 */
@Getter
@Setter
@NoArgsConstructor
public class RelatedEntityDTO extends BaseDTO {
    /**
     * Internal unique identifier of the related entity.
     */
    private UUID id;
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
