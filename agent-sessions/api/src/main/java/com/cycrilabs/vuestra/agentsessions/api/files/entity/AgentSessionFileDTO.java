package com.cycrilabs.vuestra.agentsessions.api.files.entity;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

/**
 * A stored file of a session. Size and hash refer to the bytes as uploaded, which may be
 * compressed.
 */
@Getter
@Setter
public class AgentSessionFileDTO {
    private UUID id;
    /**
     * Relative path with {@code /}, unique within the session.
     */
    private String name;
    private String mimeType;
    /**
     * Size in bytes.
     */
    private long size;
    /**
     * SHA-256 hash as lower-case hex string.
     */
    private String sha256;
}
