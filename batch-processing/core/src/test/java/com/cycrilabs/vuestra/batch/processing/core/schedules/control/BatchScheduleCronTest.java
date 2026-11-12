package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class BatchScheduleCronTest {
    @Test
    void acceptsQuartzCronAndIanaZone() {
        assertThat(BatchScheduleCron.validate("0 0 17 ? * MON-FRI", "Europe/Berlin")).isEmpty();
    }

    @Test
    void reportsInvalidCronAndZonePerField() {
        final List<APIErrorDetailDTO> errors = BatchScheduleCron.validate("0 0 25 * * ?",
                "Mars/Olympus");

        assertThat(errors).extracting(APIErrorDetailDTO::getSource)
                .containsExactly(BatchScheduleCron.CRON_EXPRESSION, BatchScheduleCron.TIME_ZONE);
        assertThat(errors.getFirst().getDetail()).startsWith("Invalid cron expression");
    }

    @Test
    void requiresCronAndZone() {
        assertThat(BatchScheduleCron.validate(" ", null))
                .extracting(APIErrorDetailDTO::getDetail)
                .containsExactly("The cron expression is required.", "The time zone is required.");
    }

    @Test
    void evaluatesCronInItsTimeZone() {
        // 17:00 in Berlin is 16:00 UTC in winter
        final List<Instant> next = BatchScheduleCron.nextExecutions("0 0 17 ? * MON-FRI",
                "Europe/Berlin", Instant.parse("2026-11-13T12:00:00Z"), 3);

        assertThat(next).containsExactly(Instant.parse("2026-11-13T16:00:00Z"),
                Instant.parse("2026-11-16T16:00:00Z"), Instant.parse("2026-11-17T16:00:00Z"));
    }

    @Test
    void stopsWhenCronNeverFiresAgain() {
        assertThat(BatchScheduleCron.nextExecutions("0 0 12 1 1 ? 2020", "UTC",
                Instant.parse("2026-11-13T12:00:00Z"), 5)).isEmpty();
        assertThat(BatchScheduleCron.nextExecution("0 0 12 1 1 ? 2020", "UTC",
                Instant.parse("2026-11-13T12:00:00Z"))).isEmpty();
    }
}
