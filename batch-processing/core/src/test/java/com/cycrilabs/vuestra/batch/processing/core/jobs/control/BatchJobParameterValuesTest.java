package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.InvalidBatchJobParametersException;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.properties.ext.entity.SelectOptionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class BatchJobParameterValuesTest {
    private static final BatchJobDefinition JOB = BatchJobDefinition.builder()
            .jobName("sample-job")
            .displayName("Sample job")
            .parameter(BatchJobParameterDTO.builder()
                    .key("days")
                    .name("Days")
                    .type(PropertyType.NUMBER)
                    .required(true)
                    .defaultValue(Integer.valueOf(7))
                    .min(BigDecimal.ONE)
                    .max(BigDecimal.valueOf(30))
                    .step(BigDecimal.ONE)
                    .build())
            .parameter(BatchJobParameterDTO.builder()
                    .key("since")
                    .name("Since")
                    .type(PropertyType.DATE)
                    .build())
            .parameter(BatchJobParameterDTO.builder()
                    .key("dryRun")
                    .name("Dry run")
                    .type(PropertyType.CHECKBOX)
                    .defaultValue(Boolean.FALSE)
                    .schedulable(false)
                    .build())
            .parameter(BatchJobParameterDTO.builder()
                    .key("modes")
                    .name("Modes")
                    .type(PropertyType.MULTI_SELECT)
                    .options(List.of(new SelectOptionDTO("full", "Full"),
                            new SelectOptionDTO("delta", "Delta")))
                    .build())
            .parameter(BatchJobParameterDTO.builder()
                    .key("ids")
                    .name("IDs")
                    .type(PropertyType.TEXT)
                    .pattern("[0-9]+(,[0-9]+)*")
                    .build())
            .build();

    private static List<String> details(final InvalidBatchJobParametersException e) {
        return e.getDetails().stream().map(APIErrorDetailDTO::getDetail).toList();
    }

    @Test
    void appliesDefaultsAndKeepsTypedValues() {
        final Map<String, Object> resolved = BatchJobParameterValues.resolve(JOB,
                Map.of("since", "2026-11-01", "dryRun", Boolean.TRUE, "modes", List.of(),
                        "ids", " "), parameter -> true, "manual executions");

        assertThat(resolved).containsExactly(Map.entry("days", 7),
                Map.entry("since", "2026-11-01"), Map.entry("dryRun", Boolean.TRUE));
    }

    @Test
    void unifiesNumbersLikePropertyValues() {
        final Map<String, Object> resolved = BatchJobParameterValues.resolve(JOB,
                Map.of("days", new BigDecimal("12")), parameter -> true, "manual executions");

        assertThat(resolved.get("days")).isEqualTo(PropertyValues.normalizeValue(12));
    }

    @Test
    void collectsAllProblems() {
        assertThatThrownBy(() -> BatchJobParameterValues.resolve(JOB,
                Map.of("days", 40, "since", "yesterday", "modes", List.of("some"), "ids", "1,x",
                        "other", "x"), parameter -> true, "manual executions"))
                .isInstanceOfSatisfying(InvalidBatchJobParametersException.class,
                        e -> assertThat(details(e)).containsExactlyInAnyOrder(
                                "Job \"sample-job\" has no parameter \"other\".",
                                "The value of \"Days\" is not between 1 and 30.",
                                "The value of \"Since\" is not a date (yyyy-MM-dd).",
                                "\"some\" is no option of \"Modes\".",
                                "Parameter \"ids\" must match the pattern \"[0-9]+(,[0-9]+)*\"."));
    }

    @Test
    void rejectsParametersThatCannotBeSet() {
        assertThatThrownBy(() -> BatchJobParameterValues.resolve(JOB,
                Map.of("dryRun", Boolean.TRUE), BatchJobParameterDTO::isSchedulable, "schedules"))
                .isInstanceOfSatisfying(InvalidBatchJobParametersException.class,
                        e -> assertThat(details(e)).containsExactly(
                                "Parameter \"dryRun\" cannot be set for schedules."));
    }

    @Test
    void namesTheParameterAsSource() {
        assertThatThrownBy(() -> BatchJobParameterValues.resolve(JOB, Map.of("days", 0),
                parameter -> true, "manual executions"))
                .isInstanceOfSatisfying(InvalidBatchJobParametersException.class,
                        e -> assertThat(e.getDetails()).extracting(APIErrorDetailDTO::getSource)
                                .containsExactly("parameters.days"));
    }

    @Test
    void usesTheDefaultOfParametersThatCannotBeSet() {
        final Map<String, Object> resolved = BatchJobParameterValues.resolve(JOB, Map.of(),
                BatchJobParameterDTO::isSchedulable, "schedules");

        assertThat(resolved).containsEntry("dryRun", Boolean.FALSE);
    }

    @Test
    void convertsValuesToJobParameters() {
        assertThat(BatchJobParameterValues.toJobParameters(Map.of("modes",
                List.of("full", "delta"), "rate", 1.5, "big", new BigDecimal("1E+3"), "dryRun",
                Boolean.TRUE))).containsAllEntriesOf(Map.of("modes", "full,delta", "rate", "1.5",
                "big", "1000", "dryRun", "true"));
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
                .parameter(BatchJobParameterDTO.builder()
                        .key("limit")
                        .name("Limit")
                        .type(PropertyType.NUMBER)
                        .required(true)
                        .manuallyChangeable(false)
                        .build())
                .parameter(BatchJobParameterDTO.builder()
                        .key("limit")
                        .name("Limit")
                        .type(PropertyType.CHECKBOX)
                        .max(BigDecimal.valueOf(3))
                        .build())
                .parameter(BatchJobParameterDTO.builder()
                        .key("mode")
                        .name("Mode")
                        .type(PropertyType.SELECT)
                        .build())
                .parameter(BatchJobParameterDTO.builder()
                        .key("size")
                        .name("Size")
                        .type(PropertyType.NUMBER)
                        .max(BigDecimal.TEN)
                        .defaultValue(20)
                        .build())
                .build();

        assertThat(BatchJobParameterValues.check(job)).containsExactly(
                "Job name \"Invalid Job\" must be kebab case.",
                "Required parameter \"limit\" needs a default value if it cannot be set for "
                        + "every start.",
                "Parameter \"limit\" is defined twice.",
                "Only NUMBER and RANGE parameters can have bounds, a step or a unit, but "
                        + "\"limit\" is CHECKBOX.",
                "Parameter \"mode\" needs options with distinct values and labels.",
                "Default value: The value of \"Size\" is not between -∞ and 10.");
    }
}
