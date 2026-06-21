package com.cycrilabs.vuestra.comments.api.comments.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.service.api.common.BaseDTO;

@Getter
@Setter
public class CommentDTO extends BaseDTO {
    private UUID id;
    private String businessType;
    private String businessIdentifier;
    private String content;
    private Status status;
    /**
     * List of related entities associated with this comment.
     * Allows the comment to be linked to multiple business entities.
     */
    private List<RelatedEntityDTO> relatedEntities = new ArrayList<>();
}
