package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.awt.*;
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

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ImageUtil {
    public static Dimension getImageDimensions(final byte[] fileContent) {
        try (final InputStream contentStream = new ByteArrayInputStream(fileContent);
                final ImageInputStream iis = ImageIO.createImageInputStream(contentStream)) {
            final Iterator<ImageReader> readers = ImageIO.getImageReaders(iis);
            if (readers.hasNext()) {
                final ImageReader reader = readers.next();
                try {
                    reader.setInput(iis, true);
                    final int width = reader.getWidth(0);
                    final int height = reader.getHeight(0);
                    return new Dimension(width, height);
                } finally {
                    reader.dispose();
                }
            }
        } catch (final IOException e) {
            // fall through
        }
        throw new IllegalArgumentException("No valid image provided to determine dimensions");
    }

    public static String toBase64(final InputStream imageStream) throws IOException {
        final byte[] fileContent = imageStream.readAllBytes();
        imageStream.close();

        final Dimension dimension = ImageUtil.getImageDimensions(fileContent);
        if (dimension.getWidth() > 1000 || dimension.getHeight() > 1000) {
            throw new IllegalArgumentException(
                    String.format(
                            "Image boundaries are too large. Max 1000x1000px allowed. Given: %spx x %spx",
                            Double.valueOf(dimension.getWidth()),
                            Double.valueOf(dimension.getHeight())));
        }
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
