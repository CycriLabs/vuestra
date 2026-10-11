package com.cycrilabs.vuestra.comments.api.comments.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.groups.ValidationGroups;

@Getter
@Setter
public class CreateCommentDTO {
    @NotBlank(groups = ValidationGroups.All.class)
    private String businessType;
    @NotBlank(groups = ValidationGroups.All.class)
    private String businessIdentifier;
    @NotBlank
    @Size(max = Constants.MAX_CONTENT_LENGTH)
    private String content;
    @NotNull
    private Status status = Status.PUBLISHED;
    @NotNull
    private String creator;
    /**
     * List of related entities to create for this comment.
     * If empty or null, no related entities will be created.
     */
    private List<@Valid CreateRelatedEntityDTO> relatedEntities = new ArrayList<>();
}
