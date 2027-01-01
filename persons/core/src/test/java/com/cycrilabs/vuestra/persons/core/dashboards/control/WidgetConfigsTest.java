package com.cycrilabs.vuestra.persons.core.dashboards.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.InvalidWidgetException;
import com.fasterxml.jackson.databind.ObjectMapper;

class WidgetConfigsTest {
    /**
     * Length of {@code {"text":""}}.
     */
    private static final int LENGTH_WITHOUT_TEXT = 11;

    @Test
    void normalizesNumbersToThoseReadFromTheColumn() throws Exception {
        final Map<String, Object> object = new HashMap<>();
        object.put("decimal", new BigDecimal("0.25"));
        object.put("none", null);
        final Map<String, Object> config = new HashMap<>();
        config.put("text", "Open issues");
        config.put("whole", BigDecimal.valueOf(10));
        config.put("long", new BigDecimal("3000000000"));
        config.put("decimal", new BigDecimal("2.50"));
        config.put("yes", true);
        config.put("none", null);
        config.put("list", Arrays.asList(BigDecimal.ONE, null, List.of(BigDecimal.TWO)));
        config.put("object", object);

        final Map<String, Object> normalized = WidgetConfigs.normalize(config);

        final ObjectMapper jackson = new ObjectMapper();
        assertThat(normalized)
                .containsEntry("whole", 10)
                .containsEntry("decimal", 2.5)
                .containsEntry("none", null)
                .isEqualTo(jackson.readValue(jackson.writeValueAsString(normalized), Map.class));
    }

    @Test
    void keepsMissingAndEmptyConfig() {
        assertThat(WidgetConfigs.normalize(null)).isNull();
        assertThat(WidgetConfigs.normalize(Map.of())).isEmpty();
    }

    @Test
    void acceptsConfigUpToTheLimit() {
        assertThat(WidgetConfigs.validate(null, "issues", "config")).isEmpty();
        assertThat(WidgetConfigs.validate(Map.of(), "issues", "config")).isEmpty();
        assertThat(WidgetConfigs.validate(configOfLength(WidgetConfigs.MAX_LENGTH), "issues",
                "config")).isEmpty();
    }

    @Test
    void rejectsConfigAboveTheLimit() {
        assertThat(WidgetConfigs.validate(configOfLength(WidgetConfigs.MAX_LENGTH + 1), "issues",
                "widgets[1].config")).hasValueSatisfying(problem -> {
                    assertThat(problem.getErrorCode()).isEqualTo(InvalidWidgetException.ERROR_CODE);
                    assertThat(problem.getSource()).isEqualTo("widgets[1].config");
                    assertThat(problem.getDetail()).isEqualTo("The settings of the widget "
                            + "\"issues\" have 10001 characters as JSON, but at most 10000 are "
                            + "allowed.");
                });
    }

    @Test
    void rejectsNumberThatCouldNotBeReadAgain() {
        final Map<String, Object> config =
                Map.of("list", List.of(Map.of("number", new BigDecimal("1e1000000000"))));

        assertThat(WidgetConfigs.validate(config, "issues", "config"))
                .hasValueSatisfying(problem -> assertThat(problem.getDetail())
                        .contains("a number that is too large"));
    }

    private static Map<String, Object> configOfLength(final int length) {
        return Map.of("text", "x".repeat(length - LENGTH_WITHOUT_TEXT));
    }
}
