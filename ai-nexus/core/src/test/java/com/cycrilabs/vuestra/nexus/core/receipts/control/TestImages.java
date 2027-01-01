package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.zip.CRC32;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;

/**
 * Generates images for the tests.
 */
class TestImages {
    static final int ADOBE_CMYK = 0;
    /** not defined for images with four channels */
    static final int ADOBE_UNKNOWN = 1;

    private static final int PNG_HEADER_LENGTH = 33;

    /**
     * An image with one color in each quarter, in the order top left, top right, bottom left,
     * bottom right.
     */
    static byte[] quarters(final String format, final int width, final int height,
            final Color... colors) throws IOException {
        final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_3BYTE_BGR);
        final Graphics2D graphics = image.createGraphics();
        for (int i = 0; i < colors.length; i++) {
            graphics.setColor(colors[i]);
            graphics.fillRect(i % 2 * (width / 2), i / 2 * (height / 2), width - width / 2,
                    height - height / 2);
        }
        graphics.dispose();
        return write(format, image);
    }

    static byte[] plain(final String format, final int width, final int height)
            throws IOException {
        return quarters(format, width, height, Color.WHITE, Color.LIGHT_GRAY, Color.GRAY,
                Color.BLACK);
    }

    static byte[] write(final String format, final BufferedImage image) throws IOException {
        final ByteArrayOutputStream content = new ByteArrayOutputStream();
        if (!ImageIO.write(image, format, content)) {
            throw new IOException("No writer for " + format);
        }
        return content.toByteArray();
    }

    static BufferedImage decode(final byte[] content) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(content));
    }

    /**
     * A JPEG with four color channels, as used for printing, which are all 0. Their meaning is
     * given by the marker of Adobe.
     */
    static byte[] cmykJpeg(final int width, final int height, final int adobeColors)
            throws IOException {
        final ImageWriter writer = ImageIO.getImageWritersByFormatName("jpeg").next();
        final ByteArrayOutputStream content = new ByteArrayOutputStream();
        try (final ImageOutputStream output = ImageIO.createImageOutputStream(content)) {
            writer.setOutput(output);
            writer.write(new IIOImage(
                    Raster.createInterleavedRaster(0, width, height, 4, null), null, null));
        } finally {
            writer.dispose();
        }
        final byte[] image = content.toByteArray();
        return ByteBuffer.allocate(image.length + 16)
                .put(image, 0, 2)
                .putShort((short) 0xFFEE).putShort((short) 14)
                .put("Adobe".getBytes(StandardCharsets.US_ASCII))
                .putShort((short) 100).putInt(0).put((byte) adobeColors)
                .put(image, 2, image.length - 2)
                .array();
    }

    /**
     * The start of a PNG with the given size in its header, but without any content.
     */
    static byte[] pngHeader(final int width, final int height) throws IOException {
        final ByteBuffer header =
                ByteBuffer.wrap(plain("png", 2, 2), 0, PNG_HEADER_LENGTH);
        header.putInt(16, width).putInt(20, height);
        final CRC32 checksum = new CRC32();
        checksum.update(header.array(), 12, 17);
        header.putInt(29, (int) checksum.getValue());
        final byte[] content = new byte[PNG_HEADER_LENGTH];
        header.get(0, content);
        return content;
    }

    static byte[] exif(final ByteOrder order, final int orientation) {
        final ByteBuffer exif = ByteBuffer.allocate(38).order(order);
        exif.put((order == ByteOrder.LITTLE_ENDIAN ? "II" : "MM")
                .getBytes(StandardCharsets.US_ASCII));
        exif.putShort((short) 42).putInt(8).putShort((short) 2);
        // another tag before the orientation: image width
        exif.putShort((short) 0x0100).putShort((short) 3).putInt(1)
                .putShort((short) 7).putShort((short) 0);
        exif.putShort((short) 0x0112).putShort((short) 3).putInt(1)
                .putShort((short) orientation).putShort((short) 0);
        return exif.array();
    }

    static byte[] withExif(final String format, final byte[] image, final byte[] exif) {
        return "png".equals(format) ? pngWithExif(image, exif) : jpegWithExif(image, exif);
    }

    private static byte[] jpegWithExif(final byte[] image, final byte[] exif) {
        final byte[] xmp = "http://ns.adobe.com/xap/1.0/\0<x/>".getBytes(StandardCharsets.US_ASCII);
        return ByteBuffer.allocate(image.length + 4 + xmp.length + 10 + exif.length)
                .put(image, 0, 2)
                .putShort((short) 0xFFE1).putShort((short) (2 + xmp.length)).put(xmp)
                .putShort((short) 0xFFE1).putShort((short) (8 + exif.length))
                .put("Exif\0\0".getBytes(StandardCharsets.US_ASCII)).put(exif)
                .put(image, 2, image.length - 2)
                .array();
    }

    private static byte[] pngWithExif(final byte[] image, final byte[] exif) {
        final byte[] type = "eXIf".getBytes(StandardCharsets.US_ASCII);
        final CRC32 checksum = new CRC32();
        checksum.update(type);
        checksum.update(exif);
        return ByteBuffer.allocate(image.length + 12 + exif.length)
                .put(image, 0, PNG_HEADER_LENGTH)
                .putInt(exif.length).put(type).put(exif).putInt((int) checksum.getValue())
                .put(image, PNG_HEADER_LENGTH, image.length - PNG_HEADER_LENGTH)
                .array();
    }
}
