package com.cycrilabs.vuestra.jpa.ext.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LikePatternsTest {
    @Test
    void containsSurroundsTheTextWithWildcards() {
        assertThat(LikePatterns.contains("Two words")).isEqualTo("%Two words%");
        assertThat(LikePatterns.contains("")).isEqualTo("%%");
    }

    @Test
    void wildcardsAndTheEscapeCharacterMatchLiterally() {
        assertThat(LikePatterns.contains("100%_a\\b")).isEqualTo("%100\\%\\_a\\\\b%");
        assertThat(LikePatterns.contains("\\%")).isEqualTo("%\\\\\\%%");
    }
}
