package com.cycrilabs.vuestra.business.identifiers.core.identifiers.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IdentifierGeneratorTest {
    private final IdentifierGenerator generator = new IdentifierGenerator();

    @Test
    void generatesWholeNumbersWithoutDecimals() {
        assertThat(generator.generateIdentifier("asdf", 8.0)).isEqualTo("asdf-8");
        assertThat(generator.generateIdentifier("asdf", 10.0)).isEqualTo("asdf-10");
        assertThat(generator.generateIdentifier("asdf", 1_000_000.0)).isEqualTo("asdf-1000000");
    }

    @Test
    void keepsTheDecimalsOfFractionalNumbers() {
        assertThat(generator.generateIdentifier("asdf", 1.5)).isEqualTo("asdf-1.5");
    }
}
