package com.cycrilabs.vuestra.orchestrator.web.infrastructure;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public final class ContentDispositions {
    private ContentDispositions() {
    }

    /**
     * Creates an inline content disposition with an ASCII fallback file name and the UTF-8 file
     * name according to RFC 6266.
     */
    public static String inline(final String fileName) {
        return of("inline", fileName);
    }

    /**
     * Creates a content disposition like {@link #inline}, but the browser saves the file instead of
     * showing it. For files whose content or MIME type cannot be trusted.
     */
    public static String attachment(final String fileName) {
        return of("attachment", fileName);
    }

    private static String of(final String type, final String fileName) {
        final String name = fileName == null ? "file" : fileName;
        final String fallback = name.replaceAll("[^\\x20-\\x7E]", "_")
                .replace("\\", "_")
                .replace("\"", "_");
        final String encoded = URLEncoder.encode(name, StandardCharsets.UTF_8)
                .replace("+", "%20");
        return type + "; filename=\"" + fallback + "\"; filename*=UTF-8''" + encoded;
    }
}
