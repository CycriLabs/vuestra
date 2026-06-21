package com.cycrilabs.vuestra.jax.rs.ext;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Provides a default media type mappings with charsets.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class MediaType {
    /**
     * Default media type for JSON with UTF-8 charset.
     */
    public static final jakarta.ws.rs.core.MediaType JSON_UTF8_TYPE =
            jakarta.ws.rs.core.MediaType.APPLICATION_JSON_TYPE.withCharset("UTF-8");
}
