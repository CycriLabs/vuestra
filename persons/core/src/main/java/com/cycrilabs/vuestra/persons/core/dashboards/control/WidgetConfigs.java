package com.cycrilabs.vuestra.persons.core.dashboards.control;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.InvalidWidgetException;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The settings ({@code config}) of a widget: free JSON that only the widget itself understands.
 */
final class WidgetConfigs {
    /**
     * Maximum length of the settings of one widget, written as JSON.
     */
    static final int MAX_LENGTH = 10_000;

    /**
     * Hibernate writes the column with Jackson, too.
     */
    private static final ObjectMapper JSON = new ObjectMapper();

    private WidgetConfigs() {
    }

    /**
     * The settings with the number types Hibernate reads from the column, see
     * {@link PropertyValues#normalize}. Otherwise an unchanged widget would be written on every
     * flush.
     */
    static Map<String, Object> normalize(final Map<String, Object> config) {
        if (config == null) {
            return null;
        }
        final Map<String, Object> normalized = new LinkedHashMap<>();
        config.forEach((key, value) -> normalized.put(key, PropertyValues.normalizeValue(value)));
        return normalized;
    }

    /**
     * Checks that the settings can be stored and read again.
     *
     * @param type
     *         the type of the widget, for the message
     * @param source
     *         the request field of the settings
     * @return the problem, or empty if the settings are valid
     */
    @NotNull
    static Optional<APIErrorDetailDTO> validate(final Map<String, Object> config,
            final String type, @NotNull final String source) {
        if (config == null) {
            return Optional.empty();
        }
        // before normalizing, which writes out all digits of a number like 1e1000000
        if (containsTooLargeNumber(config)) {
            return Optional.of(InvalidWidgetException.detail(source, MessageFormat.format(
                    "The settings of the widget \"{0}\" contain a number that is too large.",
                    type)));
        }
        final int length;
        try {
            length = JSON.writeValueAsString(normalize(config)).length();
        } catch (final JsonProcessingException e) {
            return Optional.of(InvalidWidgetException.detail(source, MessageFormat.format(
                    "The settings of the widget \"{0}\" cannot be stored as JSON.", type)));
        }
        if (length > MAX_LENGTH) {
            return Optional.of(InvalidWidgetException.detail(source, MessageFormat.format(
                    "The settings of the widget \"{0}\" have {1,number,#} characters as JSON, "
                            + "but at most {2,number,#} are allowed.", type, length,
                    MAX_LENGTH)));
        }
        return Optional.empty();
    }

    /**
     * Whether a number exceeds the range of {@link Double}, which is also the one of JavaScript.
     */
    private static boolean containsTooLargeNumber(final Object value) {
        if (value instanceof final Map<?, ?> map) {
            return map.values().stream().anyMatch(WidgetConfigs::containsTooLargeNumber);
        }
        if (value instanceof final Collection<?> collection) {
            return collection.stream().anyMatch(WidgetConfigs::containsTooLargeNumber);
        }
        return value instanceof final BigDecimal number
                && Double.isInfinite(number.doubleValue());
    }
}
