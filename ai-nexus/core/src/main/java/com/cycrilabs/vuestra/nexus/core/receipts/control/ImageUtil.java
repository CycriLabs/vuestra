package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Iterator;

import lombok.NoArgsConstructor;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.InvalidReceiptException;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ImageUtil {
    private static final int MAX_LENGTH = 1000;

    /**
     * Checks that the content is an image that can be read completely and is not too large.
     *
     * @throws InvalidReceiptException if it is not
     */
    static void validate(final byte[] fileContent) {
        try (final ImageInputStream input =
                ImageIO.createImageInputStream(new ByteArrayInputStream(fileContent))) {
            final Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw unreadable(null);
            }
            final ImageReader reader = readers.next();
            try {
                reader.setInput(input, true);
                validateSize(reader.getWidth(0), reader.getHeight(0));
                // the size is read from the header, damaged content only shows when decoding it;
                // rasters also support color spaces that cannot be converted, e.g. CMYK
                if (reader.canReadRaster()) {
                    reader.readRaster(0, null);
                } else {
                    reader.read(0);
                }
            } finally {
                reader.dispose();
            }
        } catch (final InvalidReceiptException e) {
            throw e;
        } catch (final IOException | RuntimeException e) {
            // the content is in memory, and readers also fail with unchecked exceptions
            throw unreadable(e);
        }
    }

    private static void validateSize(final int width, final int height) {
        if (width > MAX_LENGTH || height > MAX_LENGTH) {
            throw new InvalidReceiptException(String.format(
                    "The image is too large. Max. %1$d x %1$d px are allowed, "
                            + "given: %2$d x %3$d px.",
                    Integer.valueOf(MAX_LENGTH), Integer.valueOf(width),
                    Integer.valueOf(height)));
        }
    }

    private static InvalidReceiptException unreadable(final Exception cause) {
        return new InvalidReceiptException(
                "The file is not a readable image. Use a JPEG or PNG file.", cause);
    }

    public static String toBase64(final InputStream imageStream) throws IOException {
        final byte[] fileContent = imageStream.readAllBytes();
        imageStream.close();

        validate(fileContent);
        return Base64.getEncoder().encodeToString(fileContent);
    }

    public static String calculateChecksum(final String content) {
        try {
            final MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            final byte[] hashBytes = messageDigest.digest(content.getBytes());
            final StringBuilder hashHex = new StringBuilder();
            for (final byte b : hashBytes) {
                hashHex.append(String.format("%02x", Byte.valueOf(b)));
            }
            return hashHex.toString();
        } catch (final NoSuchAlgorithmException e) {
            // fixed algorithm, should never happen
            return String.valueOf(content.hashCode());
        }
    }
}
