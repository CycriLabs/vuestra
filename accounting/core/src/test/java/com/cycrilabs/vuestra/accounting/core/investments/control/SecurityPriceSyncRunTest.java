package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncStatus;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncTrigger;

class SecurityPriceSyncRunTest {
    private static final Instant STARTED = Instant.parse("2026-10-16T17:00:00Z");
    private static final Instant FINISHED = STARTED.plusSeconds(3);

    private static SecurityPriceSyncRun run(final int securities) {
        final SecurityPriceSyncRun run = new SecurityPriceSyncRun(
                SecurityPriceSyncTrigger.SCHEDULED, "yfinance", STARTED, null);
        run.securities(securities);
        return run;
    }

    @Test
    void isRunningUntilFinished() {
        final SecurityPriceSyncRun run = run(2);
        run.succeed();

        final SecurityPriceSyncDTO running = run.snapshot();

        assertThat(running.getStatus()).isEqualTo(SecurityPriceSyncStatus.RUNNING);
        assertThat(running.getTrigger()).isEqualTo(SecurityPriceSyncTrigger.SCHEDULED);
        assertThat(running.getProvider()).isEqualTo("yfinance");
        assertThat(running.getStartedAt()).isEqualTo(STARTED);
        assertThat(running.getFinishedAt()).isNull();
        assertThat(running.getSecurities()).isEqualTo(2);
        assertThat(running.getSucceeded()).isEqualTo(1);
    }

    @Test
    void succeedsWithoutFailures() {
        final SecurityPriceSyncRun run = run(2);
        run.succeed();
        run.succeed();

        final SecurityPriceSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
        assertThat(result.getFinishedAt()).isEqualTo(FINISHED);
        assertThat(result.getFailures()).isEmpty();
    }

    @Test
    void succeedsWithoutSecurities() {
        assertThat(run(0).finish(FINISHED).getStatus())
                .isEqualTo(SecurityPriceSyncStatus.SUCCEEDED);
    }

    @Test
    void partiallyFailsIfSomeSecuritiesFail() {
        final SecurityPriceSyncRun run = run(2);
        final UUID failed = UUID.randomUUID();
        run.succeed();
        run.fail(failed, "SAP", "yfinance returned no price");

        final SecurityPriceSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getFailures()).singleElement().satisfies(failure -> {
            assertThat(failure.getSecurityId()).isEqualTo(failed);
            assertThat(failure.getTicker()).isEqualTo("SAP");
            assertThat(failure.getMessage()).isEqualTo("yfinance returned no price");
        });
    }

    @Test
    void failsIfAllSecuritiesFail() {
        final SecurityPriceSyncRun run = run(1);
        run.fail(UUID.randomUUID(), "SAP", "not reachable");

        assertThat(run.finish(FINISHED).getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
    }

    @Test
    void partiallyFailsIfStoppedAfterSomeSecurities() {
        final SecurityPriceSyncRun run = run(3);
        run.succeed();
        run.abort("too many requests");

        final SecurityPriceSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(SecurityPriceSyncStatus.PARTIALLY_FAILED);
        assertThat(result.getError()).isEqualTo("too many requests");
    }

    @Test
    void failsIfStoppedBeforeAnySecurity() {
        final SecurityPriceSyncRun run = run(0);
        run.abort("Unexpected error");

        assertThat(run.finish(FINISHED).getStatus()).isEqualTo(SecurityPriceSyncStatus.FAILED);
    }

    @Test
    void becomesTheLastSuccessUnlessItFailed() {
        final Instant previous = STARTED.minus(1, ChronoUnit.DAYS);
        final SecurityPriceSyncRun partial = new SecurityPriceSyncRun(
                SecurityPriceSyncTrigger.MANUAL, "yfinance", STARTED, previous);
        partial.securities(2);
        partial.succeed();
        partial.fail(UUID.randomUUID(), "SAP", "failed");
        final SecurityPriceSyncRun failed = new SecurityPriceSyncRun(
                SecurityPriceSyncTrigger.MANUAL, "yfinance", STARTED, previous);
        failed.securities(1);
        failed.fail(UUID.randomUUID(), "SAP", "failed");

        assertThat(partial.snapshot().getLastSuccessAt()).isEqualTo(previous);
        assertThat(partial.finish(FINISHED).getLastSuccessAt()).isEqualTo(FINISHED);
        assertThat(failed.finish(FINISHED).getLastSuccessAt()).isEqualTo(previous);
        assertThat(run(0).finish(FINISHED).getLastSuccessAt()).isEqualTo(FINISHED);
    }

    @Test
    void limitsTheFailuresKept() {
        final int count = SecurityPriceSyncRun.MAX_FAILURES + 5;
        final SecurityPriceSyncRun run = run(count);
        for (int i = 0; i < count; i++) {
            run.fail(UUID.randomUUID(), "T" + i, "failed");
        }

        final SecurityPriceSyncDTO result = run.finish(FINISHED);

        assertThat(result.getFailed()).isEqualTo(count);
        assertThat(result.getFailures()).hasSize(SecurityPriceSyncRun.MAX_FAILURES);
    }

    @Test
    void snapshotsAreCopies() {
        final SecurityPriceSyncRun run = run(1);
        final SecurityPriceSyncDTO snapshot = run.snapshot();

        run.fail(UUID.randomUUID(), "SAP", "failed");

        assertThat(snapshot.getFailures()).isEmpty();
        assertThat(snapshot.getFailed()).isZero();
    }
}
