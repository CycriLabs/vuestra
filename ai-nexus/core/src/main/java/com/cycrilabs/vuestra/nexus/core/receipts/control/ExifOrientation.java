package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.awt.geom.AffineTransform;
import java.nio.BufferUnderflowException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import lombok.NoArgsConstructor;

/**
 * Reads the orientation from the EXIF data of an image. {@code ImageIO} ignores it when it decodes
 * an image. The values 1 to 8 are those of the EXIF standard, 1 is an upright image.
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
class ExifOrientation {
    static final int UPRIGHT = 1;

    private static final int JPEG_START = 0xFFD8;
    private static final int JPEG_MARKER_PREFIX = 0xFF;
    private static final int JPEG_APP1 = 0xE1;
    private static final int JPEG_START_OF_SCAN = 0xDA;
    private static final byte[] EXIF_HEADER = "Exif\0\0".getBytes(StandardCharsets.US_ASCII);

    private static final long PNG_START = 0x89504E470D0A1A0AL;
    private static final int PNG_EXIF_CHUNK = 0x65584966;
    private static final int PNG_CHECKSUM_LENGTH = 4;

    private static final short LITTLE_ENDIAN = 0x4949;
    private static final int TAG_ORIENTATION = 0x0112;
    private static final int TAG_LENGTH = 12;

    /**
     * Returns the orientation of a JPEG or PNG. Images without EXIF data, or with EXIF data that is
     * damaged, count as upright.
     */
    static int read(final byte[] image) {
        try {
            final ByteBuffer exif = findExif(ByteBuffer.wrap(image));
            return exif == null ? UPRIGHT : readOrientation(exif);
        } catch (final BufferUnderflowException | IllegalArgumentException
                | IndexOutOfBoundsException e) {
            // a length or an offset points behind the end of the data
            return UPRIGHT;
        }
    }

    /**
     * Returns the transformation that turns an image of the given size upright.
     */
    static AffineTransform toUpright(final int orientation, final int width, final int height) {
        return switch (orientation) {
            case 2 -> new AffineTransform(-1, 0, 0, 1, width, 0);
            case 3 -> new AffineTransform(-1, 0, 0, -1, width, height);
            case 4 -> new AffineTransform(1, 0, 0, -1, 0, height);
            case 5 -> new AffineTransform(0, 1, 1, 0, 0, 0);
            case 6 -> new AffineTransform(0, 1, -1, 0, height, 0);
            case 7 -> new AffineTransform(0, -1, -1, 0, height, width);
            case 8 -> new AffineTransform(0, -1, 1, 0, 0, width);
            default -> new AffineTransform();
        };
    }

    /**
     * Returns whether width and height change places when the image is turned upright.
     */
    static boolean swapsSides(final int orientation) {
        return orientation >= 5;
    }

    private static ByteBuffer findExif(final ByteBuffer image) {
        if (Short.toUnsignedInt(image.getShort(0)) == JPEG_START) {
            return findExifInJpeg(image.position(Short.BYTES));
        }
        if (image.getLong(0) == PNG_START) {
            return findExifInPng(image.position(Long.BYTES));
        }
        return null;
    }

    private static ByteBuffer findExifInJpeg(final ByteBuffer image) {
        while (Byte.toUnsignedInt(image.get()) == JPEG_MARKER_PREFIX) {
            int marker = Byte.toUnsignedInt(image.get());
            while (marker == JPEG_MARKER_PREFIX) {
                // markers can be preceded by any number of fill bytes
                marker = Byte.toUnsignedInt(image.get());
            }
            if (marker == JPEG_START_OF_SCAN) {
                return null;
            }
            // the length includes its own two bytes
            final int length = Short.toUnsignedInt(image.getShort()) - Short.BYTES;
            if (marker == JPEG_APP1 && startsWithExifHeader(image, length)) {
                return image.slice(image.position() + EXIF_HEADER.length,
                        length - EXIF_HEADER.length);
            }
            image.position(image.position() + length);
        }
        return null;
    }

    private static boolean startsWithExifHeader(final ByteBuffer image, final int length) {
        // APP1 is also used for XMP data
        if (length < EXIF_HEADER.length) {
            return false;
        }
        final byte[] header = new byte[EXIF_HEADER.length];
        image.get(image.position(), header);
        return Arrays.equals(header, EXIF_HEADER);
    }

    private static ByteBuffer findExifInPng(final ByteBuffer image) {
        while (image.hasRemaining()) {
            final int length = image.getInt();
            final int type = image.getInt();
            if (type == PNG_EXIF_CHUNK) {
                return image.slice(image.position(), length);
            }
            image.position(Math.addExact(image.position(), length));
            image.position(image.position() + PNG_CHECKSUM_LENGTH);
        }
        return null;
    }

    /**
     * EXIF data has the structure of a TIFF file: byte order, the number 42, the offset of the
     * first directory. A directory is the number of its tags, followed by the tags.
     */
    private static int readOrientation(final ByteBuffer exif) {
        exif.order(exif.getShort(0) == LITTLE_ENDIAN
                ? ByteOrder.LITTLE_ENDIAN
                : ByteOrder.BIG_ENDIAN);
        final int directory = exif.getInt(4);
        final int tagCount = Short.toUnsignedInt(exif.getShort(directory));
        for (int i = 0; i < tagCount; i++) {
            final int tag = directory + Short.BYTES + i * TAG_LENGTH;
            if (Short.toUnsignedInt(exif.getShort(tag)) == TAG_ORIENTATION) {
                // behind the number of the tag, its type and the number of its values
                final int orientation = Short.toUnsignedInt(exif.getShort(tag + 8));
                return orientation >= 1 && orientation <= 8 ? orientation : UPRIGHT;
            }
        }
        return UPRIGHT;
    }
}
