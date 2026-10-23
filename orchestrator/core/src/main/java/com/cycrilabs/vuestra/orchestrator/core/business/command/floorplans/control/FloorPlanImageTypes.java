package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

/**
 * Detects the image types allowed as floor plan backgrounds by their content instead of the
 * content type sent by the client, since the images are served back to browsers.
 */
public final class FloorPlanImageTypes {
    /**
     * Number of leading bytes needed to detect the type.
     */
    public static final int HEADER_LENGTH = 12;

    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n' };
    private static final byte[] JPEG = { (byte) 0xFF, (byte) 0xD8, (byte) 0xFF };
    private static final byte[] RIFF = "RIFF".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] WEBP = "WEBP".getBytes(StandardCharsets.US_ASCII);

    private FloorPlanImageTypes() {
    }

    /**
     * The MIME type of a PNG, JPEG or WebP image starting with the given bytes.
     */
    public static Optional<String> detect(final byte[] header) {
        if (startsWith(header, 0, PNG)) {
            return Optional.of("image/png");
        }
        if (startsWith(header, 0, JPEG)) {
            return Optional.of("image/jpeg");
        }
        if (startsWith(header, 0, RIFF) && startsWith(header, 8, WEBP)) {
            return Optional.of("image/webp");
        }
        return Optional.empty();
    }

    private static boolean startsWith(final byte[] data, final int offset, final byte[] prefix) {
        return data.length >= offset + prefix.length
                && Arrays.equals(data, offset, offset + prefix.length, prefix, 0, prefix.length);
    }
}
