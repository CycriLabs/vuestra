package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Iterator;
import java.util.Set;

import lombok.NoArgsConstructor;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageOutputStream;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.InvalidReceiptException;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ImageUtil {
    /**
     * Maximum number of pixels (width x height) of the image for the model. It is no maximum
     * length, because that would make long, narrow receipts too narrow to read.
     */
    static final int MAX_MODEL_PIXELS = 4_000_000;
    /**
     * Maximum number of pixels of an uploaded image. It limits the memory that is needed to decode
     * the image, and allows photos with 50 megapixels.
     */
    static final int MAX_PIXELS = 60_000_000;

    private static final String MIME_TYPE_JPEG = "image/jpeg";
    private static final Set<String> MODEL_MIME_TYPES = Set.of(MIME_TYPE_JPEG, "image/png");
    private static final float JPEG_QUALITY = 0.9f;

    /**
     * Returns the image for the model: upright, and with at most {@link #MAX_MODEL_PIXELS}. An
     * upright JPEG or PNG within this size is returned unchanged, everything else as JPEG.
     *
     * @throws InvalidReceiptException if the content is no image that can be read completely, or if
     *         it has more than {@link #MAX_PIXELS}
     */
    static ModelImage toModelImage(final byte[] fileContent) {
        try (final ImageInputStream input =
                ImageIO.createImageInputStream(new ByteArrayInputStream(fileContent))) {
            final Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw unreadable(null);
            }
            final ImageReader reader = readers.next();
            try {
                reader.setInput(input, true);
                return toModelImage(fileContent, reader);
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

    private static ModelImage toModelImage(final byte[] fileContent, final ImageReader reader)
            throws IOException {
        // the size is read from the header, without decoding the image
        final int width = reader.getWidth(0);
        final int height = reader.getHeight(0);
        final long pixels = (long) width * height;
        if (pixels > MAX_PIXELS) {
            throw tooLarge(width, height);
        }

        final String mimeType = reader.getOriginatingProvider().getMIMETypes()[0];
        final int orientation = ExifOrientation.read(fileContent);
        if (pixels <= MAX_MODEL_PIXELS && orientation == ExifOrientation.UPRIGHT
                && MODEL_MIME_TYPES.contains(mimeType)) {
            checkContent(reader);
            return new ModelImage(fileContent, mimeType);
        }

        final double scale = Math.min(1, Math.sqrt((double) MAX_MODEL_PIXELS / pixels));
        final int scaledWidth = Math.max(1, (int) (width * scale));
        final int scaledHeight = Math.max(1, (int) (height * scale));
        final BufferedImage source = read(reader, (int) (1 / scale));
        return new ModelImage(
                writeJpeg(convert(source, scaledWidth, scaledHeight, orientation)),
                MIME_TYPE_JPEG);
    }

    /**
     * Damaged content only shows when it is decoded. Rasters also support color spaces that cannot
     * be converted.
     */
    private static void checkContent(final ImageReader reader) throws IOException {
        if (reader.canReadRaster()) {
            reader.readRaster(0, null);
        } else {
            reader.read(0);
        }
    }

    /**
     * Reads only every n-th pixel in both directions, so that a very large image is never in memory
     * completely.
     */
    private static BufferedImage read(final ImageReader reader, final int subsampling)
            throws IOException {
        final ImageReadParam param = reader.getDefaultReadParam();
        param.setSourceSubsampling(subsampling, subsampling, 0, 0);
        return reader.read(0, param);
    }

    /**
     * Scales the image to the given size, turns it upright and puts it on a white background, all
     * in one step. Width and height are those before turning it.
     */
    private static BufferedImage convert(final BufferedImage source, final int width,
            final int height, final int orientation) {
        final boolean swapsSides = ExifOrientation.swapsSides(orientation);
        final BufferedImage target = new BufferedImage(swapsSides ? height : width,
                swapsSides ? width : height, BufferedImage.TYPE_3BYTE_BGR);
        final AffineTransform transform = ExifOrientation.toUpright(orientation, width, height);
        transform.scale((double) width / source.getWidth(), (double) height / source.getHeight());

        final Graphics2D graphics = target.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, target.getWidth(), target.getHeight());
            graphics.drawImage(source, transform, null);
        } finally {
            graphics.dispose();
        }
        return target;
    }

    private static byte[] writeJpeg(final BufferedImage image) throws IOException {
        final ImageWriter writer = ImageIO.getImageWritersByMIMEType(MIME_TYPE_JPEG).next();
        final ByteArrayOutputStream content = new ByteArrayOutputStream();
        try (final MemoryCacheImageOutputStream output =
                new MemoryCacheImageOutputStream(content)) {
            final ImageWriteParam param = writer.getDefaultWriteParam();
            param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            param.setCompressionQuality(JPEG_QUALITY);
            writer.setOutput(output);
            writer.write(null, new IIOImage(image, null, null), param);
        } finally {
            writer.dispose();
        }
        return content.toByteArray();
    }

    private static InvalidReceiptException tooLarge(final int width, final int height) {
        return new InvalidReceiptException(String.format(
                "The image is too large. Max. %d megapixels are allowed, given: %d x %d px.",
                Integer.valueOf(MAX_PIXELS / 1_000_000), Integer.valueOf(width),
                Integer.valueOf(height)));
    }

    private static InvalidReceiptException unreadable(final Exception cause) {
        return new InvalidReceiptException(
                "The file is not a readable image. Use a JPEG or PNG file.", cause);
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
