package com.cycrilabs.vuestra.accounting.core.sync.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class SyncRunGateTest {
    private final SyncRunGate<String> gate = new SyncRunGate<>();

    @Test
    void letsOneRunInAtATime() {
        assertThat(gate.tryEnter("first")).isTrue();
        assertThat(gate.tryEnter("second")).isFalse();
        assertThat(gate.tryReserve("second")).isFalse();
        assertThat(gate.takeReserved()).isEmpty();

        gate.exit("second");
        assertThat(gate.isRunning()).isTrue();
        gate.exit("first");
        assertThat(gate.isRunning()).isFalse();
    }

    @Test
    void handsAReservedRunOverOnce() {
        assertThat(gate.tryReserve("manual")).isTrue();
        assertThat(gate.isRunning()).isTrue();

        assertThat(gate.takeReserved()).contains("manual");
        assertThat(gate.takeReserved()).isEmpty();
        assertThat(gate.isRunning()).isTrue();

        gate.exit("manual");
        assertThat(gate.isRunning()).isFalse();
    }
}
