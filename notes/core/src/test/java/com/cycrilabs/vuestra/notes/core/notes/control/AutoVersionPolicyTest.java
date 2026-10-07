package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

class AutoVersionPolicyTest {
    private static final LocalDateTime NOW = LocalDateTime.of(2026, 10, 7, 12, 0);

    @Test
    void doesNotSnapshotUnchangedNotes() {
        assertThat(AutoVersionPolicy.shouldSnapshot(false, null, NOW)).isFalse();
    }

    @Test
    void snapshotsIfNoVersionExists() {
        assertThat(AutoVersionPolicy.shouldSnapshot(true, null, NOW)).isTrue();
    }

    @Test
    void throttlesSnapshots() {
        assertThat(AutoVersionPolicy.shouldSnapshot(true, NOW.minusMinutes(5), NOW)).isFalse();
        assertThat(AutoVersionPolicy.shouldSnapshot(true, NOW.minusMinutes(15), NOW)).isFalse();
        assertThat(AutoVersionPolicy.shouldSnapshot(true, NOW.minusMinutes(16), NOW)).isTrue();
    }
}
