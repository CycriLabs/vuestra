package com.cycrilabs.vuestra.nexus.core.receipts.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class ExifOrientationTest {
    private static int read(final String format, final byte[] exif) throws IOException {
        return ExifOrientation.read(
                TestImages.withExif(format, TestImages.plain(format, 4, 2), exif));
    }

    @ParameterizedTest
    @ValueSource(strings = { "jpg", "png" })
    void readsTheOrientationInBothByteOrders(final String format) throws IOException {
        for (int orientation = 1; orientation <= 8; orientation++) {
            assertThat(read(format, TestImages.exif(ByteOrder.BIG_ENDIAN, orientation)))
                    .isEqualTo(orientation);
            assertThat(read(format, TestImages.exif(ByteOrder.LITTLE_ENDIAN, orientation)))
                    .isEqualTo(orientation);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "jpg", "png", "gif" })
    void imagesWithoutExifDataAreUpright(final String format) throws IOException {
        assertThat(ExifOrientation.read(TestImages.plain(format, 4, 2))).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = { "jpg", "png" })
    void unknownOrientationsAreUpright(final String format) throws IOException {
        assertThat(read(format, TestImages.exif(ByteOrder.BIG_ENDIAN, 0))).isEqualTo(1);
        assertThat(read(format, TestImages.exif(ByteOrder.BIG_ENDIAN, 9))).isEqualTo(1);
    }

    @ParameterizedTest
    @ValueSource(strings = { "jpg", "png" })
    void damagedExifDataIsUpright(final String format) throws IOException {
        final byte[] exif = TestImages.exif(ByteOrder.BIG_ENDIAN, 6);

        for (int length = 0; length < 30; length++) {
            assertThat(read(format, Arrays.copyOf(exif, length))).isEqualTo(1);
        }
        assertThat(read(format, ByteBuffer.wrap(exif.clone()).putInt(4, -5).array()))
                .isEqualTo(1);
        assertThat(read(format, ByteBuffer.wrap(exif.clone()).putInt(4, 5000).array()))
                .isEqualTo(1);
    }

    @Test
    void truncatedFilesAreUpright() throws IOException {
        assertThat(ExifOrientation.read(new byte[0])).isEqualTo(1);
        for (final String format : new String[] { "jpg", "png" }) {
            final byte[] image = TestImages.withExif(format, TestImages.plain(format, 4, 2),
                    TestImages.exif(ByteOrder.BIG_ENDIAN, 6));
            for (int length = 0; length < 40; length++) {
                assertThat(ExifOrientation.read(Arrays.copyOf(image, length))).isEqualTo(1);
            }
        }
    }
}
