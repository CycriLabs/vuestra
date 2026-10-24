package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

class FloorPlanImageTypesTest {
    private static byte[] bytes(final int... values) {
        final byte[] result = new byte[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = (byte) values[i];
        }
        return result;
    }

    @Test
    void detectsPngJpegAndWebp() {
        assertThat(FloorPlanImageTypes.detect(
                bytes(0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 13)))
                .contains("image/png");
        assertThat(FloorPlanImageTypes.detect(bytes(0xFF, 0xD8, 0xFF, 0xE0))).contains("image/jpeg");
        assertThat(FloorPlanImageTypes.detect(
                "RIFF\u0000\u0000\u0000\u0000WEBP".getBytes(StandardCharsets.ISO_8859_1)))
                .contains("image/webp");
    }

    @Test
    void rejectsOtherContent() {
        assertThat(FloorPlanImageTypes.detect(
                "<svg xmlns=\"http://www.w3.org/2000/svg\"/>".getBytes(StandardCharsets.UTF_8)))
                .isEmpty();
        assertThat(FloorPlanImageTypes.detect(
                "RIFF\u0000\u0000\u0000\u0000WAVE".getBytes(StandardCharsets.ISO_8859_1)))
                .isEmpty();
        assertThat(FloorPlanImageTypes.detect(bytes(0x89, 'P'))).isEmpty();
        assertThat(FloorPlanImageTypes.detect(new byte[0])).isEmpty();
    }
}
