package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.documents.entity;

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
public class DocumentsFilterParamDTO extends ListRequestParamDTO {
    /**
     * Words that each must be contained in the display name, the original name, the description
     * or a tag of the document.
     */
    @QueryParam("search")
    private String search;
    @QueryParam("documentType")
    private DocumentType documentType;
    @QueryParam("tag")
    private String tag;
    @QueryParam("folderId")
    private UUID folderId;
    /**
     * If {@code true}, only documents without folder are returned.
     */
    @QueryParam("unfiled")
    private boolean unfiled;
    /**
     * If {@code true}, only documents without document type are returned.
     */
    @QueryParam("unclassified")
    private boolean unclassified;
    /**
     * Only documents with this status are returned; deleted documents are only returned with
     * status {@link AttachmentStatus#DELETED}.
     */
    @QueryParam("status")
    private AttachmentStatus status;
    /**
     * Prefix of the MIME type, e.g. {@code image/}.
     */
    @QueryParam("fileType")
    private String fileType;
    @QueryParam("contentHash")
    private String contentHash;
}
