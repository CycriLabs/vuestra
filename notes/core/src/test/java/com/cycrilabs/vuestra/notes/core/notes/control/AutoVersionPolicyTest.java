package com.cycrilabs.vuestra.notes.core.notes.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.Test;

class AutoVersionPolicyTest {
    private static final Instant NOW = Instant.parse("2026-10-07T12:00:00Z");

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
        assertThat(AutoVersionPolicy.shouldSnapshot(true, NOW.minus(Duration.ofMinutes(5)), NOW)).isFalse();
        assertThat(AutoVersionPolicy.shouldSnapshot(true, NOW.minus(Duration.ofMinutes(15)), NOW)).isFalse();
        assertThat(AutoVersionPolicy.shouldSnapshot(true, NOW.minus(Duration.ofMinutes(16)), NOW)).isTrue();
    }
}
