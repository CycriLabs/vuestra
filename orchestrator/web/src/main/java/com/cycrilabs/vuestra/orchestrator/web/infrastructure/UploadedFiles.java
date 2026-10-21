package com.cycrilabs.vuestra.orchestrator.web.infrastructure;

import jakarta.ws.rs.BadRequestException;

import org.jboss.resteasy.reactive.multipart.FileUpload;

import com.cycrilabs.vuestra.orchestrator.api.shared.entity.UploadedFile;

public final class UploadedFiles {
    private UploadedFiles() {
    }

    /**
     * Maps the file part of a multipart request without reading it; the content is streamed from
     * the temporary file Quarkus REST stored it in.
     */
    public static UploadedFile of(final FileUpload upload) {
        if (upload == null) {
            throw new BadRequestException("A file is required");
        }
        return new UploadedFile(upload.uploadedFile(), upload.fileName(), upload.contentType(),
                upload.size());
    }
}
