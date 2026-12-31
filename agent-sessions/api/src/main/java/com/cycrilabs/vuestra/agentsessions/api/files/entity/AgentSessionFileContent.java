package com.cycrilabs.vuestra.agentsessions.api.files.entity;

import java.nio.file.Path;

/**
 * The received content of a file. It stays in a temporary file, so it is never held in memory.
 *
 * @param path
 *         temporary file holding the content
 * @param size
 *         size of the content in bytes
 * @param sha256
 *         SHA-256 hash computed from the content, as lower-case hex string
 */
public record AgentSessionFileContent(Path path, long size, String sha256) {
}
