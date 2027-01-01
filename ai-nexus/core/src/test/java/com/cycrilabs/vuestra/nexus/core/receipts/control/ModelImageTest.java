package com.cycrilabs.vuestra.nexus.core.receipts.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.InvalidReceiptException;

class ModelImageTest {
    private static void assertRejected(final ThrowingCallable call, final String message) {
        assertThatThrownBy(call)
                .isInstanceOf(InvalidReceiptException.class)
                .hasMessage(message);
    }

    private static void assertUnreadable(final byte[] content) {
        assertRejected(() -> ImageUtil.toModelImage(content),
                "The file is not a readable image. Use a JPEG or PNG file.");
    }

    private static void assertColor(final BufferedImage image, final double x, final double y,
            final Color expected) {
        final Color actual = new Color(
                image.getRGB((int) (x * image.getWidth()), (int) (y * image.getHeight())));
        // the colors of a JPEG are not exact
        assertThat(actual.getRed()).isCloseTo(expected.getRed(), within(8));
        assertThat(actual.getGreen()).isCloseTo(expected.getGreen(), within(8));
        assertThat(actual.getBlue()).isCloseTo(expected.getBlue(), within(8));
    }

    private static BufferedImage assertJpeg(final ModelImage image, final int width,
            final int height) throws IOException {
        assertThat(image.mimeType()).isEqualTo("image/jpeg");
        assertThat(image.content()).startsWith(0xFF, 0xD8);
        final BufferedImage decoded = TestImages.decode(image.content());
        assertThat(decoded.getWidth()).isEqualTo(width);
        assertThat(decoded.getHeight()).isEqualTo(height);
        return decoded;
    }

    @ParameterizedTest
    @CsvSource({ "jpg, image/jpeg", "png, image/png" })
    void keepsImagesUpToTheMaximumSize(final String format, final String mimeType)
            throws IOException {
        for (final int[] size : new int[][] { { 300, 500 }, { 2000, 2000 }, { 500, 8000 } }) {
            final byte[] content = TestImages.plain(format, size[0], size[1]);

            final ModelImage image = ImageUtil.toModelImage(content);

            assertThat(image.content()).isSameAs(content);
            assertThat(image.mimeType()).isEqualTo(mimeType);
        }
    }

    @ParameterizedTest
    @CsvSource({
            // one pixel too wide
            "jpg, 2001, 2000, 2000, 1999",
            "png, 2001, 2000, 2000, 1999",
            // photos of a phone with 12 and 50 megapixels
            "jpg, 3024, 4032, 1732, 2309",
            "png, 3024, 4032, 1732, 2309",
            "jpg, 6144, 8160, 1735, 2304",
            // long, narrow receipts
            "jpg, 1000, 5000, 894, 4472",
            "png, 1000, 5000, 894, 4472" })
    void scalesLargerImagesDown(final String format, final int width, final int height,
            final int expectedWidth, final int expectedHeight) throws IOException {
        final byte[] content = TestImages.quarters(format, width, height, Color.RED, Color.GREEN,
                Color.BLUE, Color.YELLOW);

        final BufferedImage image =
                assertJpeg(ImageUtil.toModelImage(content), expectedWidth, expectedHeight);

        assertThat(expectedWidth * expectedHeight)
                .isLessThanOrEqualTo(ImageUtil.MAX_MODEL_PIXELS);
        assertColor(image, 0.01, 0.01, Color.RED);
        assertColor(image, 0.99, 0.01, Color.GREEN);
        assertColor(image, 0.01, 0.99, Color.BLUE);
        assertColor(image, 0.99, 0.99, Color.YELLOW);
        assertColor(image, 0.49, 0.49, Color.RED);
        assertColor(image, 0.51, 0.51, Color.YELLOW);
    }

    /**
     * The colors are those of the stored quarters: the EXIF standard defines for each orientation
     * which side of the upright image the first row and the first column are.
     */
    @ParameterizedTest
    @CsvSource({
            "1, RED, GREEN, BLUE, YELLOW",
            "2, GREEN, RED, YELLOW, BLUE",
            "3, YELLOW, BLUE, GREEN, RED",
            "4, BLUE, YELLOW, RED, GREEN",
            "5, RED, BLUE, GREEN, YELLOW",
            "6, GREEN, YELLOW, RED, BLUE",
            "7, YELLOW, GREEN, BLUE, RED",
            "8, BLUE, RED, YELLOW, GREEN" })
    void turnsImagesUpright(final int orientation, final String topLeft, final String topRight,
            final String bottomLeft, final String bottomRight) throws IOException {
        final Color[] stored = { Color.decode(rgb(topLeft)), Color.decode(rgb(topRight)),
                Color.decode(rgb(bottomLeft)), Color.decode(rgb(bottomRight)) };
        final boolean swapped = orientation >= 5;

        for (final String format : new String[] { "jpg", "png" }) {
            // the upright images are 200 x 400 px, and 3000 x 4000 px scaled to 1732 x 2309 px
            final byte[] small = TestImages.withExif(format,
                    TestImages.quarters(format, swapped ? 400 : 200, swapped ? 200 : 400, stored),
                    TestImages.exif(ByteOrder.BIG_ENDIAN, orientation));
            final byte[] large = TestImages.withExif(format,
                    TestImages.quarters(format, swapped ? 4000 : 3000, swapped ? 3000 : 4000,
                            stored),
                    TestImages.exif(ByteOrder.LITTLE_ENDIAN, orientation));

            final ModelImage smallImage = ImageUtil.toModelImage(small);
            if (orientation == 1) {
                assertThat(smallImage.content()).isSameAs(small);
            } else {
                assertUpright(assertJpeg(smallImage, 200, 400));
            }
            assertUpright(assertJpeg(ImageUtil.toModelImage(large), 1732, 2309));
        }
    }

    private static String rgb(final String color) {
        return switch (color) {
            case "RED" -> "#FF0000";
            case "GREEN" -> "#00FF00";
            case "BLUE" -> "#0000FF";
            default -> "#FFFF00";
        };
    }

    private static void assertUpright(final BufferedImage image) {
        assertColor(image, 0, 0, Color.RED);
        assertColor(image, 0.999, 0, Color.GREEN);
        assertColor(image, 0, 0.999, Color.BLUE);
        assertColor(image, 0.999, 0.999, Color.YELLOW);
    }

    @Test
    void transparentAreasBecomeWhite() throws IOException {
        final BufferedImage source =
                new BufferedImage(3000, 2000, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D graphics = source.createGraphics();
        graphics.setColor(Color.BLACK);
        graphics.fillRect(0, 0, 1500, 2000);
        graphics.dispose();

        final BufferedImage image = assertJpeg(
                ImageUtil.toModelImage(TestImages.write("png", source)), 2449, 1632);

        assertColor(image, 0.25, 0.5, Color.BLACK);
        assertColor(image, 0.75, 0.5, Color.WHITE);
    }

    @Test
    void convertsOtherTypesToJpeg() throws IOException {
        final BufferedImage image = assertJpeg(
                ImageUtil.toModelImage(TestImages.quarters("gif", 200, 100, Color.RED,
                        Color.GREEN, Color.BLUE, Color.YELLOW)),
                200, 100);

        assertUpright(image);
    }

    @Test
    void acceptsImagesUpToTheLimitOfPixels() throws IOException {
        final byte[] content = TestImages.write("png",
                new BufferedImage(7500, 8000, BufferedImage.TYPE_BYTE_BINARY));

        assertJpeg(ImageUtil.toModelImage(content), 1936, 2065);
    }

    @Test
    void rejectsImagesAboveTheLimitOfPixelsWithoutDecodingThem() throws IOException {
        // there is nothing to decode behind the header, which would be reported as unreadable
        assertRejected(() -> ImageUtil.toModelImage(TestImages.pngHeader(7501, 8000)),
                "The image is too large. Max. 60 megapixels are allowed, given: 7501 x 8000 px.");
        // more pixels than an int can count
        assertRejected(() -> ImageUtil.toModelImage(TestImages.pngHeader(70_000, 70_000)),
                "The image is too large. Max. 60 megapixels are allowed, "
                        + "given: 70000 x 70000 px.");
        assertUnreadable(TestImages.pngHeader(7500, 8000));
    }

    @Test
    void scalesLargeJpegsWithCmykColors() throws IOException {
        final byte[] content = TestImages.cmykJpeg(3000, 2000, TestImages.ADOBE_CMYK);

        // all color channels of the image are 0, which Adobe uses for the full color
        assertColor(assertJpeg(ImageUtil.toModelImage(content), 2449, 1632), 0.5, 0.5,
                Color.BLACK);
    }

    @Test
    void rejectsLargeImagesWithUnsupportedColors() throws IOException {
        assertUnreadable(TestImages.cmykJpeg(3000, 2000, TestImages.ADOBE_UNKNOWN));
    }

    @Test
    void keepsSmallImagesWithUnsupportedColors() throws IOException {
        final byte[] content = TestImages.cmykJpeg(300, 200, TestImages.ADOBE_UNKNOWN);

        assertThat(ImageUtil.toModelImage(content).content()).isSameAs(content);
    }

    @Test
    void rejectsFilesThatAreNoImage() {
        assertUnreadable(new byte[0]);
        assertUnreadable("no image".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void rejectsImagesWithADamagedHeader() throws IOException {
        assertUnreadable(Arrays.copyOf(TestImages.plain("jpg", 100, 100), 30));
        assertUnreadable(Arrays.copyOf(TestImages.plain("png", 100, 100), 20));
    }

    @ParameterizedTest
    @ValueSource(ints = { 100, 3000, 6000 })
    void rejectsImagesWithDamagedContent(final int width) throws IOException {
        final byte[] content = TestImages.plain("png", width, width);

        assertUnreadable(Arrays.copyOf(content, content.length / 2));
    }
}
