package com.cycrilabs.vuestra.comments.client.rest.comments.entity;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
public class CommentRequestParamDTO extends ListRequestParamDTO {
    @QueryParam("businessType")
    private String businessType;
    @QueryParam("businessIdentifier")
    private String businessIdentifier;
    /**
     * Filter comments by the business type of their related entities.
     */
    @QueryParam("relatedEntityBusinessType")
    private String relatedEntityBusinessType;
    /**
     * Filter comments by the business identifier of their related entities.
     */
    @QueryParam("relatedEntityBusinessIdentifier")
    private String relatedEntityBusinessIdentifier;
}
