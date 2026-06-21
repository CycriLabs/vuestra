package com.cycrilabs.vuestra.utility.strings;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.time.Month;

import org.junit.jupiter.api.Test;

class SlugifierTest {
    @Test
    void shouldSlugifyString() {
        assertEquals("release-vuestra-platform-1-0", Slugifier.slugify("Release Vuestra-Platform 1.0"));
        assertEquals("release", Slugifier.slugify("#Release $&/%''=\""));
    }

    @Test
    void shouldAttachDateToSlug() {
        final LocalDateTime time = LocalDateTime.of(2023, Month.JANUARY, 1, 0, 0);

        assertEquals("2023-01-01-release-vuestra-platform-1-0", Slugifier.slugify("Release Vuestra-Platform 1.0", time));
        assertEquals("2023-01-01-release", Slugifier.slugify("#Release $&/%''=\"", time));
    }
}
