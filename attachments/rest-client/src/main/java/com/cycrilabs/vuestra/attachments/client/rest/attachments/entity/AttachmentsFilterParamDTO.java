package com.cycrilabs.vuestra.attachments.client.rest.attachments.entity;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class AttachmentsFilterParamDTO extends ListRequestParamDTO {
    @QueryParam("businessModule")
    private String businessModule;
    @QueryParam("businessType")
    private String businessType;
    @QueryParam("businessIdentifier")
    private String businessIdentifier;
    /**
     * Only attachments with this status are returned.
     */
    @QueryParam("status")
    private AttachmentStatus status;
    /**
     * If {@code true}, attachments with status {@link AttachmentStatus#DELETED} are not returned.
     */
    @QueryParam("excludeDeleted")
    private boolean excludeDeleted;
}
