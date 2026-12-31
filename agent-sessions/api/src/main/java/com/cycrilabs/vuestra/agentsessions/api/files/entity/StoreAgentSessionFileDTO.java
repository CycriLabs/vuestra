package com.cycrilabs.vuestra.agentsessions.api.files.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Describes one uploaded file of a session.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StoreAgentSessionFileDTO {
    public static final int MAX_NAME_LENGTH = 512;
    public static final int MAX_MIME_TYPE_LENGTH = 255;

    /**
     * Relative path with {@code /}, e.g. {@code <id>/subagents/agent-1.jsonl.gz}. Clients restore
     * the files under this path, so it must not lead out of their directory.
     */
    private String name;
    /**
     * MIME type of the bytes as uploaded; {@code application/octet-stream} if missing.
     */
    private String mimeType;
    /**
     * SHA-256 hash of the bytes as uploaded, as hex string.
     */
    private String sha256;
}
