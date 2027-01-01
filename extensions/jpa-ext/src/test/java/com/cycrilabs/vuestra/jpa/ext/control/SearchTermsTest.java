package com.cycrilabs.vuestra.jpa.ext.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SearchTermsTest {
    @Test
    void splitsIntoDistinctLowerCasedWords() {
        assertThat(SearchTerms.words("  Foo bar\tFOO ")).containsExactly("foo", "bar");
    }

    @Test
    void nullAndBlankInputHaveNoWords() {
        assertThat(SearchTerms.words(null)).isEmpty();
        assertThat(SearchTerms.words("  ")).isEmpty();
    }
}
