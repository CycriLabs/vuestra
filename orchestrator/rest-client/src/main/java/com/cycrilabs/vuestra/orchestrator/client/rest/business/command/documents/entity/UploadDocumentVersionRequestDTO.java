package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.documents.entity;

import lombok.Getter;
import lombok.Setter;

import org.jboss.resteasy.reactive.RestForm;
import org.jboss.resteasy.reactive.multipart.FileUpload;

@Getter
@Setter
public class UploadDocumentVersionRequestDTO {
    /**
     * The new content; its name and content type become the original name and MIME type of the
     * document.
     */
    @RestForm("document")
    private FileUpload attachment;
}
