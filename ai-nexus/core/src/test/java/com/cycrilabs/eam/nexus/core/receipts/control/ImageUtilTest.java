package com.cycrilabs.eam.nexus.core.receipts.control;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.nexus.core.receipts.control.ImageUtil;

class ImageUtilTest {
    @Test
    void testCalculateSHA() {
        final String input = "Hello, World!";
        final String expectedHash =
                "dffd6021bb2bd5b0af676290809ec3a53191dd81c7f70a4b28688a362182986f";

        final String actualHash = ImageUtil.calculateChecksum(input);

        assertEquals(expectedHash, actualHash,
                "The calculated hash should match the expected hash.");
    }
}
