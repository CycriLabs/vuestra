package com.cycrilabs.vuestra.projects.core.issues.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

class IssueRanksTest {
    @Test
    void ranksTheFirstIssue() {
        assertThat(IssueRanks.between(null, null)).isEqualTo("a0");
    }

    @Test
    void appendsAndPrependsByIncrementingAndDecrementingTheInteger() {
        assertThat(IssueRanks.between("a0", null)).isEqualTo("a1");
        assertThat(IssueRanks.between("az", null)).isEqualTo("b00");
        assertThat(IssueRanks.between("c00z", null)).isEqualTo("c010");
        assertThat(IssueRanks.between(null, "a0")).isEqualTo("Zz");
        assertThat(IssueRanks.between(null, "b00")).isEqualTo("az");
    }

    @Test
    void ranksBetweenTwoIssues() {
        assertThat(IssueRanks.between("a0", "a2")).isEqualTo("a1");
        assertThat(IssueRanks.between("a0", "a1")).isEqualTo("a0V");
        assertThat(IssueRanks.between("a0V", "a1")).isEqualTo("a0l");
        assertThat(IssueRanks.between("a0", "a0V")).isEqualTo("a0G");
        assertThat(IssueRanks.between("a1", "b00")).isEqualTo("a2");
        assertThat(IssueRanks.between("az", "b00")).isEqualTo("azV");
    }

    @Test
    void ranksBeforeAnIssueWithFraction() {
        assertThat(IssueRanks.between(null, "a0V")).isEqualTo("a0");
    }

    @Test
    void acceptsTheRanksOfExistingIssues() {
        // V8 ranks the existing issues c000, c001, ... per project
        assertThat(IssueRanks.isValid("c000")).isTrue();
        assertThat(IssueRanks.isValid("c00z")).isTrue();
        assertThat(IssueRanks.between("c000", "c001")).isEqualTo("c000V");
    }

    @Test
    void rejectsInvalidRanks() {
        assertThat(IssueRanks.isValid("")).isFalse();
        assertThat(IssueRanks.isValid("a")).isFalse();
        assertThat(IssueRanks.isValid("a0V0")).isFalse();
        assertThat(IssueRanks.isValid("a-")).isFalse();
        assertThat(IssueRanks.isValid("0a")).isFalse();
        assertThatThrownBy(() -> IssueRanks.between("a1", "a0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> IssueRanks.between("a1", "a1"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void keepsRanksShortWhenAppending() {
        String rank = IssueRanks.between(null, null);
        for (int i = 0; i < 100_000; i++) {
            final String next = IssueRanks.between(rank, null);
            assertThat(next).isGreaterThan(rank);
            rank = next;
        }
        assertThat(rank).hasSizeLessThanOrEqualTo(4);
    }

    @Test
    void keepsRanksShortWhenPrepending() {
        String rank = IssueRanks.between(null, null);
        for (int i = 0; i < 100_000; i++) {
            final String previous = IssueRanks.between(null, rank);
            assertThat(previous).isLessThan(rank);
            rank = previous;
        }
        assertThat(rank).hasSizeLessThanOrEqualTo(4);
    }

    @Test
    void keepsTheOrderOfRandomMoves() {
        final Random random = new Random(42);
        final List<String> ranks = new ArrayList<>(List.of(IssueRanks.between(null, null)));
        for (int i = 0; i < 5_000; i++) {
            final int position = random.nextInt(ranks.size() + 1);
            final String before = position == 0 ? null : ranks.get(position - 1);
            final String after = position == ranks.size() ? null : ranks.get(position);

            final String rank = IssueRanks.between(before, after);

            assertThat(IssueRanks.isValid(rank)).as(rank).isTrue();
            if (before != null) {
                assertThat(rank).isGreaterThan(before);
            }
            if (after != null) {
                assertThat(rank).isLessThan(after);
            }
            ranks.add(position, rank);
        }
        assertThat(ranks).isSorted();
    }
}
