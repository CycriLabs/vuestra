package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SearchTermsTest {
    @Test
    void splitsIntoDistinctLowerCaseWords() {
        assertThat(SearchTerms.words("  Foo bar\tFOO ")).containsExactly("foo", "bar");
        assertThat(SearchTerms.words(null)).isEmpty();
        assertThat(SearchTerms.words("  ")).isEmpty();
    }

    @Test
    void escapesLikeWildcards() {
        assertThat(SearchTerms.containsPattern("50%_a\\b")).isEqualTo("%50\\%\\_a\\\\b%");
    }
}
