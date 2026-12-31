package com.cycrilabs.vuestra.nexus.core.receipts.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.InvalidReceiptException;

class ImageUtilValidationTest {
    private static byte[] image(final String format, final int width, final int height)
            throws IOException {
        final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        final Random random = new Random(1);
        for (int x = 0; x < width; x++) {
            image.setRGB(x, height / 2, random.nextInt());
        }
        final ByteArrayOutputStream content = new ByteArrayOutputStream();
        ImageIO.write(image, format, content);
        return content.toByteArray();
    }

    private static void assertUnreadable(final byte[] content) {
        assertThatThrownBy(() -> ImageUtil.validate(content))
                .isInstanceOf(InvalidReceiptException.class)
                .hasMessage("The file is not a readable image. Use a JPEG or PNG file.");
    }

    @Test
    void acceptsReadableImagesUpToTheMaximumSize() {
        assertThatCode(() -> ImageUtil.validate(image("png", 1000, 1000)))
                .doesNotThrowAnyException();
        assertThatCode(() -> ImageUtil.validate(image("jpg", 1000, 1000)))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsFilesThatAreNoImage() {
        assertUnreadable(new byte[0]);
        assertUnreadable("no image".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void rejectsImagesWithADamagedHeader() throws IOException {
        assertUnreadable(Arrays.copyOf(image("jpg", 100, 100), 30));
        assertUnreadable(Arrays.copyOf(image("png", 100, 100), 20));
    }

    @Test
    void rejectsImagesWithDamagedContent() throws IOException {
        final byte[] content = image("png", 100, 100);

        assertUnreadable(Arrays.copyOf(content, content.length / 2));
    }

    @Test
    void rejectsImagesThatAreTooLarge() {
        assertThatThrownBy(() -> ImageUtil.validate(image("png", 1001, 10)))
                .isInstanceOf(InvalidReceiptException.class)
                .hasMessage("The image is too large. Max. 1000 x 1000 px are allowed, "
                        + "given: 1001 x 10 px.");
    }
}
