package com.cycrilabs.vuestra.business.identifiers.core.identifiers.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.boundary.InvalidIdentifierPatternException;

class IdentifierPatternTest {
    private static final LocalDate DATE = LocalDate.of(2026, 11, 10);

    @Test
    void appendsTheNumberToPatternsWithoutPlaceholder() {
        assertThat(IdentifierPattern.normalize("asdf")).isEqualTo("asdf-<number>");
        assertThat(IdentifierPattern.normalize("A-<number>-B")).isEqualTo("A-<number>-B");
    }

    @Test
    void rendersWholeNumbers() throws InvalidIdentifierPatternException {
        final IdentifierPattern pattern = IdentifierPattern.parse("asdf-<number>", null);

        assertThat(pattern.render(8, DATE)).isEqualTo("asdf-8");
        assertThat(pattern.render(1_000_000, DATE)).isEqualTo("asdf-1000000");
    }

    @Test
    void placesTheNumberAnywhere() throws InvalidIdentifierPatternException {
        assertThat(IdentifierPattern.parse("Project-<number>-A", "").render(7, DATE))
                .isEqualTo("Project-7-A");
        assertThat(IdentifierPattern.parse("<number>", null).render(7, DATE)).isEqualTo("7");
    }

    @Test
    void formatsTheNumber() throws InvalidIdentifierPatternException {
        assertThat(IdentifierPattern.parse("INV-<number>", "%04d").render(7, DATE))
                .isEqualTo("INV-0007");
    }

    @Test
    void rendersDatePlaceholders() throws InvalidIdentifierPatternException {
        assertThat(IdentifierPattern.parse("MY-KEY-<yyyy>-<number>", null).render(1, DATE))
                .isEqualTo("MY-KEY-2026-1");
        assertThat(IdentifierPattern.parse("INV-<yyyyMM>-<number>", "%04d").render(1, DATE))
                .isEqualTo("INV-202611-0001");
    }

    @Test
    void periodIsTheDateParts() throws InvalidIdentifierPatternException {
        assertThat(IdentifierPattern.parse("<yyyy>-<MM>-<number>", null).period(DATE))
                .isEqualTo("2026/11");
        assertThat(IdentifierPattern.parse("asdf-<number>", null).period(DATE)).isEmpty();
    }

    @Test
    void keepsTextThatIsNoPlaceholder() throws InvalidIdentifierPatternException {
        assertThat(IdentifierPattern.parse("a<>b<c-<number>", null).render(1, DATE))
                .isEqualTo("a<>b<c-1");
    }

    @Test
    void rejectsPatternsWithoutExactlyOneNumber() {
        assertThatThrownBy(() -> IdentifierPattern.parse("asdf", null))
                .isInstanceOf(InvalidIdentifierPatternException.class);
        assertThatThrownBy(() -> IdentifierPattern.parse("<number>-<number>", null))
                .isInstanceOf(InvalidIdentifierPatternException.class);
    }

    @Test
    void rejectsPlaceholdersThatAreNoDatePattern() {
        assertThatThrownBy(() -> IdentifierPattern.parse("<Number>", null))
                .isInstanceOf(InvalidIdentifierPatternException.class);
        assertThatThrownBy(() -> IdentifierPattern.parse("<abc>-<number>", null))
                .isInstanceOf(InvalidIdentifierPatternException.class);
        // a date has no time of day
        assertThatThrownBy(() -> IdentifierPattern.parse("<HH>-<number>", null))
                .isInstanceOf(InvalidIdentifierPatternException.class);
    }

    @Test
    void rejectsFormatsThatCannotFormatTheNumber() {
        assertThatThrownBy(() -> IdentifierPattern.parse("<number>", "%.2f"))
                .isInstanceOf(InvalidIdentifierPatternException.class);
        assertThatThrownBy(() -> IdentifierPattern.parse("<number>", "%d-%d"))
                .isInstanceOf(InvalidIdentifierPatternException.class);
        assertThatThrownBy(() -> IdentifierPattern.parse("<number>", "fixed"))
                .isInstanceOf(InvalidIdentifierPatternException.class);
    }
}
