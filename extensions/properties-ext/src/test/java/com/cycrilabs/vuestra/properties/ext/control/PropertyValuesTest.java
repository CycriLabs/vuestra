package com.cycrilabs.vuestra.properties.ext.control;

import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.definition;
import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.number;
import static com.cycrilabs.vuestra.properties.ext.control.PropertyTestData.select;
import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class PropertyValuesTest {
    static List<Arguments> validValues() {
        return List.of(
                Arguments.of(definition("t", PropertyType.TEXT), "Window seat"),
                Arguments.of(definition("t", PropertyType.TEXTAREA), "a\nb"),
                Arguments.of(definition("u", PropertyType.URL), "https://example.org/a?b=c"),
                Arguments.of(number("n", 0, 50), 27),
                Arguments.of(number("n", 0, 50), new BigDecimal("27.5")),
                Arguments.of(definition("r", PropertyType.RANGE), -3),
                Arguments.of(definition("d", PropertyType.DATE), "2026-11-07"),
                Arguments.of(definition("c", PropertyType.CHECKBOX), false),
                Arguments.of(definition("c", PropertyType.COLOR), "#3B82f6"),
                Arguments.of(select("s", PropertyType.SELECT, "a", "b"), "b"),
                Arguments.of(select("m", PropertyType.MULTI_SELECT, "a", "b"), List.of("a", "b")));
    }

    @ParameterizedTest
    @MethodSource("validValues")
    void acceptsValidValues(final PropertyDefinitionDTO definition, final Object value) {
        assertThat(PropertyValues.validateValue(definition, value, "p")).isEmpty();
    }

    static List<Arguments> invalidValues() {
        return List.of(
                Arguments.of(definition("t", PropertyType.TEXT), 5,
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(definition("t", PropertyType.TEXT), "x".repeat(256),
                        PropertyValues.PROPERTY_TOO_LONG),
                Arguments.of(definition("u", PropertyType.URL), "ftp://example.org",
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(definition("u", PropertyType.URL), "not a url",
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(number("n", 0, 50), "27", PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(number("n", 0, 50), 51, PropertyValues.PROPERTY_OUT_OF_RANGE),
                Arguments.of(number("n", 10, null), 9.5, PropertyValues.PROPERTY_OUT_OF_RANGE),
                Arguments.of(definition("d", PropertyType.DATE), "07.11.2026",
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(definition("c", PropertyType.CHECKBOX), "true",
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(definition("c", PropertyType.COLOR), "blue",
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(select("s", PropertyType.SELECT, "a"), "c",
                        PropertyValues.PROPERTY_OPTION_UNKNOWN),
                Arguments.of(select("s", PropertyType.SELECT, "a"), List.of("a"),
                        PropertyValues.PROPERTY_VALUE_INVALID),
                Arguments.of(select("m", PropertyType.MULTI_SELECT, "a"), List.of("a", "c"),
                        PropertyValues.PROPERTY_OPTION_UNKNOWN),
                Arguments.of(select("m", PropertyType.MULTI_SELECT, "a"), List.of("a", "a"),
                        PropertyValues.PROPERTY_VALUE_INVALID));
    }

    @ParameterizedTest
    @MethodSource("invalidValues")
    void rejectsInvalidValues(final PropertyDefinitionDTO definition, final Object value,
            final String errorCode) {
        assertThat(PropertyValues.validateValue(definition, value, "p"))
                .get()
                .extracting(APIErrorDetailDTO::getErrorCode, APIErrorDetailDTO::getSource)
                .containsExactly(errorCode, "p");
    }

    @Test
    void textUsesOwnMaxLength() {
        final PropertyDefinitionDTO definition = definition("t", PropertyType.TEXT);
        definition.setMaxLength(3);

        assertThat(PropertyValues.validateValue(definition, "abcd", "p")).get()
                .extracting(APIErrorDetailDTO::getErrorCode)
                .isEqualTo(PropertyValues.PROPERTY_TOO_LONG);
    }

    @Test
    void checksRequiredValuesOnlyOnRequest() {
        final PropertyDefinitionDTO required = definition("monitor", PropertyType.CHECKBOX);
        required.setRequired(true);
        final Map<String, Object> values = Map.of("other", true);

        assertThat(PropertyValues.validate(List.of(required), values, "properties", false))
                .isEmpty();
        assertThat(PropertyValues.validate(List.of(required), values, "properties", true))
                .extracting(APIErrorDetailDTO::getErrorCode, APIErrorDetailDTO::getSource)
                .containsExactly(org.assertj.core.groups.Tuple.tuple(
                        PropertyValues.PROPERTY_REQUIRED, "properties.monitor"));
    }

    @Test
    void ignoresValuesOfUnknownKeys() {
        assertThat(PropertyValues.validate(List.of(definition("a", PropertyType.TEXT)),
                Map.of("b", 5), "properties", true)).isEmpty();
    }

    @Test
    void normalizeKeepsDefinedNonEmptyValuesWithUnifiedNumbers() {
        final Map<String, Object> values = new HashMap<>();
        values.put("size", new BigDecimal("27"));
        values.put("ratio", new BigDecimal("1.50"));
        values.put("note", " ");
        values.put("tags", List.of());
        values.put("gone", "x");
        values.put("none", null);

        assertThat(PropertyValues.normalize(List.of(number("size", null, null),
                number("ratio", null, null), definition("note", PropertyType.TEXT),
                definition("tags", PropertyType.MULTI_SELECT),
                definition("none", PropertyType.TEXT)), values))
                .containsExactlyInAnyOrderEntriesOf(Map.of("size", 27, "ratio", 1.5));
    }

    @Test
    void withDefaultsFillsMissingValues() {
        final PropertyDefinitionDTO monitor = definition("monitor", PropertyType.CHECKBOX);
        monitor.setDefaultValue(true);
        final PropertyDefinitionDTO size = number("size", null, null);
        size.setDefaultValue(new BigDecimal("24"));

        assertThat(PropertyValues.withDefaults(List.of(monitor, size), Map.of("size", 27)))
                .containsExactlyInAnyOrderEntriesOf(Map.of("monitor", true, "size", 27));
    }
}
