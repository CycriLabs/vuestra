package com.cycrilabs.vuestra.orchestrator.api.shared.entity;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A file uploaded with a multipart request. The content stays in the temporary file the request
 * was stored in and is streamed from there, so it is never held in memory.
 *
 * @param path temporary file holding the content
 * @param fileName name of the file as sent by the client
 * @param mimeType content type of the file as sent by the client; may be blank
 * @param size size of the file in bytes
 */
public record UploadedFile(Path path, String fileName, String mimeType, long size) {
    public InputStream open() throws IOException {
        return Files.newInputStream(path);
    }
}
