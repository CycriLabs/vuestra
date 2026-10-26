package com.cycrilabs.vuestra.attachments.core.attachments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Arrays;

import org.junit.jupiter.api.Test;

class TagNormalizerTest {
    @Test
    void normalizesSingleTag() {
        assertThat(TagNormalizer.normalize("  #Work ")).isEqualTo("work");
        assertThat(TagNormalizer.normalize("##Ideas")).isEqualTo("ideas");
        assertThat(TagNormalizer.normalize("#")).isNull();
        assertThat(TagNormalizer.normalize("   ")).isNull();
        assertThat(TagNormalizer.normalize((String) null)).isNull();
    }

    @Test
    void truncatesLongTags() {
        assertThat(TagNormalizer.normalize("x".repeat(100))).hasSize(TagNormalizer.MAX_LENGTH);
    }

    @Test
    void normalizesCollectionToDistinctSortedTags() {
        assertThat(TagNormalizer.normalize(Arrays.asList("b", "#A", "a", null, " ", "B ")))
                .containsExactly("a", "b");
    }
}
