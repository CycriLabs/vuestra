package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.InvalidBatchJobParametersException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class BatchJobParameterValuesTest {
    private static final BatchJobDefinition JOB = BatchJobDefinition.builder()
            .jobName("sample-job")
            .displayName("Sample job")
            .parameter(BatchJobParameterDefinition.builder()
                    .name("days")
                    .label("Days")
                    .type(BatchJobParameterType.INTEGER)
                    .required(true)
                    .defaultValue("7")
                    .min("1")
                    .max("30")
                    .build())
            .parameter(BatchJobParameterDefinition.builder()
                    .name("since")
                    .label("Since")
                    .type(BatchJobParameterType.DATE)
                    .build())
            .parameter(BatchJobParameterDefinition.builder()
                    .name("dryRun")
                    .label("Dry run")
                    .type(BatchJobParameterType.BOOLEAN)
                    .defaultValue("false")
                    .schedulable(false)
                    .build())
            .parameter(BatchJobParameterDefinition.builder()
                    .name("mode")
                    .label("Mode")
                    .type(BatchJobParameterType.STRING)
                    .allowedValue("FULL")
                    .allowedValue("DELTA")
                    .build())
            .build();

    @Test
    void appliesDefaultsAndNormalizesValues() {
        final Map<String, String> resolved = BatchJobParameterValues.resolve(JOB,
                Map.of("since", " 2026-11-01", "dryRun", "TRUE", "mode", ""),
                parameter -> true, "manual executions");

        assertThat(resolved).containsExactly(Map.entry("days", "7"),
                Map.entry("since", "2026-11-01"), Map.entry("dryRun", "true"));
    }

    @Test
    void collectsAllProblems() {
        assertThatThrownBy(() -> BatchJobParameterValues.resolve(JOB,
                Map.of("days", "40", "since", "yesterday", "mode", "SOME", "other", "x"),
                parameter -> true, "manual executions"))
                .isInstanceOfSatisfying(InvalidBatchJobParametersException.class,
                        e -> assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getDetail)
                                .containsExactlyInAnyOrder(
                                "Job \"sample-job\" has no parameter \"other\".",
                                "Parameter \"days\" must be at most 30.",
                                "Parameter \"since\" must be a date (YYYY-MM-DD), but is "
                                        + "\"yesterday\".",
                                "Parameter \"mode\" must be one of FULL, DELTA."));
    }

    @Test
    void rejectsParametersThatCannotBeSet() {
        assertThatThrownBy(() -> BatchJobParameterValues.resolve(JOB, Map.of("dryRun", "true"),
                BatchJobParameterDefinition::isSchedulable, "schedules"))
                .isInstanceOfSatisfying(InvalidBatchJobParametersException.class,
                        e -> assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getDetail)
                                .containsExactly(
                                "Parameter \"dryRun\" cannot be set for schedules."));
    }

    @Test
    void namesTheParameterAsSource() {
        assertThatThrownBy(() -> BatchJobParameterValues.resolve(JOB, Map.of("days", "0"),
                parameter -> true, "manual executions"))
                .isInstanceOfSatisfying(InvalidBatchJobParametersException.class,
                        e -> assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getSource)
                                .containsExactly("parameters.days"));
    }

    @Test
    void usesTheDefaultOfParametersThatCannotBeSet() {
        final Map<String, String> resolved = BatchJobParameterValues.resolve(JOB, Map.of(),
                BatchJobParameterDefinition::isSchedulable, "schedules");

        assertThat(resolved).containsEntry("dryRun", "false");
    }

    @Test
    void normalizesDateTimesToUtc() {
        assertThat(BatchJobParameterValues.normalize(BatchJobParameterType.DATETIME,
                "2026-11-12T09:00:00+01:00")).isEqualTo("2026-11-12T08:00:00Z");
        assertThat(BatchJobParameterValues.normalize(BatchJobParameterType.DECIMAL, "1.50"))
                .isEqualTo("1.50");
    }

    @Test
    void acceptsAValidDefinition() {
        assertThat(BatchJobParameterValues.check(JOB)).isEmpty();
    }

    @Test
    void reportsAnInvalidDefinition() {
        final BatchJobDefinition job = BatchJobDefinition.builder()
                .jobName("Invalid Job")
                .displayName("Invalid")
                .parameter(BatchJobParameterDefinition.builder()
                        .name("limit")
                        .label("Limit")
                        .type(BatchJobParameterType.INTEGER)
                        .required(true)
                        .manuallyChangeable(false)
                        .build())
                .parameter(BatchJobParameterDefinition.builder()
                        .name("limit")
                        .label("Limit")
                        .type(BatchJobParameterType.BOOLEAN)
                        .max("3")
                        .build())
                .build();

        assertThat(BatchJobParameterValues.check(job)).containsExactly(
                "Job name \"Invalid Job\" must be kebab case.",
                "Required parameter \"limit\" needs a default value if it cannot be set for "
                        + "every start.",
                "Parameter \"limit\" is defined twice.",
                "Parameter \"limit\" of type BOOLEAN cannot have bounds.");
    }
}
