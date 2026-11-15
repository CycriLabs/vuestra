package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.InvalidBatchJobParametersException;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;

class BatchSchedulesTest {
    private static final BatchJobDefinition JOB = BatchJobDefinition.builder()
            .jobName("sample-job")
            .displayName("Sample job")
            .parameter(BatchJobParameterDTO.builder()
                    .key("days")
                    .name("Days")
                    .type(PropertyType.NUMBER)
                    .defaultValue(7)
                    .build())
            .parameter(BatchJobParameterDTO.builder()
                    .key("dryRun")
                    .name("Dry run")
                    .type(PropertyType.CHECKBOX)
                    .defaultValue(Boolean.FALSE)
                    .schedulable(false)
                    .build())
            .build();

    @Test
    void storesOnlyGivenValuesNormalized() {
        assertThat(BatchSchedules.storedParameters(JOB, Map.of("days", new BigDecimal("14"))))
                .containsExactly(Map.entry("days", 14));
        assertThat(BatchSchedules.storedParameters(JOB, Map.of("days", ""))).isEmpty();
        assertThat(BatchSchedules.storedParameters(JOB, null)).isEmpty();
    }

    @Test
    void rejectsParametersThatCannotBeScheduled() {
        assertThatThrownBy(() -> BatchSchedules.storedParameters(JOB,
                Map.of("dryRun", Boolean.TRUE)))
                .isInstanceOf(InvalidBatchJobParametersException.class)
                .hasMessage("Parameter \"dryRun\" cannot be set for schedules.");
    }

    @Test
    void firesWithDefaultsForMissingValues() {
        assertThat(BatchSchedules.resolveParameters(JOB, Map.of()))
                .containsExactly(Map.entry("days", "7"), Map.entry("dryRun", "false"));
    }
}
