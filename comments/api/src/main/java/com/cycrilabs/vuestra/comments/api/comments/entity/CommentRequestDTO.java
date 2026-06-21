package com.cycrilabs.vuestra.comments.api.comments.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
public class CommentRequestDTO extends PageRequestDTO {
    private String businessType;
    private String businessIdentifier;
    /**
     * Filter comments by the business type of their related entities.
     */
    private String relatedEntityBusinessType;
    /**
     * Filter comments by the business identifier of their related entities.
     */
    private String relatedEntityBusinessIdentifier;
}
