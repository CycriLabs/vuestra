package com.cycrilabs.vuestra.attachments.client.rest.attachments.entity;

import java.util.UUID;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;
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
    /**
     * Words that each must be contained in the display name, the original name, the description
     * or a tag of the attachment.
     */
    @QueryParam("search")
    private String search;
    @QueryParam("documentType")
    private DocumentType documentType;
    @QueryParam("tag")
    private String tag;
    /**
     * Prefix of the MIME type, e.g. {@code image/}.
     */
    @QueryParam("fileType")
    private String fileType;
    @QueryParam("contentHash")
    private String contentHash;
    @QueryParam("folderId")
    private UUID folderId;
    /**
     * If {@code true}, only attachments without folder are returned.
     */
    @QueryParam("unfiled")
    private boolean unfiled;
    /**
     * If {@code true}, only attachments without document type are returned.
     */
    @QueryParam("unclassified")
    private boolean unclassified;
}
