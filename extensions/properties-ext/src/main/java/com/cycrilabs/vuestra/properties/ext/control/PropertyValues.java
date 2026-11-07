package com.cycrilabs.vuestra.properties.ext.control;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URI;
import java.net.URISyntaxException;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyLimits;
import com.cycrilabs.vuestra.properties.ext.entity.SelectOptionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Values of user-defined properties: a map from the key of a definition to its value. A missing
 * key, {@code null}, a blank text and an empty list all mean that the property has no value.
 */
public final class PropertyValues {
    public static final String PROPERTY_VALUE_INVALID = "PROPERTY_VALUE_INVALID";
    public static final String PROPERTY_OPTION_UNKNOWN = "PROPERTY_OPTION_UNKNOWN";
    public static final String PROPERTY_OUT_OF_RANGE = "PROPERTY_OUT_OF_RANGE";
    public static final String PROPERTY_TOO_LONG = "PROPERTY_TOO_LONG";
    public static final String PROPERTY_REQUIRED = "PROPERTY_REQUIRED";

    private static final Pattern COLOR = Pattern.compile("^#[0-9a-fA-F]{6}$");

    private PropertyValues() {
    }

    /**
     * The values of the defined properties, without empty values and with numbers as
     * {@link Integer}, {@link Long}, {@link BigInteger} or {@link Double}. Values read with JSON-B
     * contain {@link BigDecimal}s, which never equal what Hibernate reads back from a JSON
     * column (with Jackson), so an entity would be written on every flush.
     */
    @NotNull
    public static Map<String, Object> normalize(
            @NotNull final Collection<PropertyDefinitionDTO> definitions,
            final Map<String, ?> values) {
        final Map<String, Object> normalized = new LinkedHashMap<>();
        if (values == null) {
            return normalized;
        }
        for (final PropertyDefinitionDTO definition : definitions) {
            final Object value = values.get(definition.getKey());
            if (!isEmpty(value)) {
                normalized.put(definition.getKey(), normalizeValue(value));
            }
        }
        return normalized;
    }

    /**
     * The values with the default values of the definitions for properties without value.
     */
    @NotNull
    public static Map<String, Object> withDefaults(
            @NotNull final Collection<PropertyDefinitionDTO> definitions,
            final Map<String, ?> values) {
        final Map<String, Object> result = new LinkedHashMap<>();
        if (values != null) {
            result.putAll(values);
        }
        for (final PropertyDefinitionDTO definition : definitions) {
            if (isEmpty(result.get(definition.getKey()))
                    && !isEmpty(definition.getDefaultValue())) {
                result.put(definition.getKey(), normalizeValue(definition.getDefaultValue()));
            }
        }
        return result;
    }

    /**
     * Checks the values of the defined properties; values of other keys are ignored.
     *
     * @param sourcePrefix
     *         path of the values, e.g. {@code properties}; the source of an error is the prefix,
     *         a dot and the key
     * @param checkRequired
     *         whether properties marked as required need a value; modules turn it off where older
     *         data must stay saveable
     * @return the violations, empty if the values are valid
     */
    @NotNull
    public static List<APIErrorDetailDTO> validate(
            @NotNull final Collection<PropertyDefinitionDTO> definitions,
            final Map<String, ?> values, @NotNull final String sourcePrefix,
            final boolean checkRequired) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        for (final PropertyDefinitionDTO definition : definitions) {
            final Object value = values == null ? null : values.get(definition.getKey());
            final String source = sourcePrefix + "." + definition.getKey();
            if (isEmpty(value)) {
                if (checkRequired && definition.isRequired()) {
                    errors.add(error(PROPERTY_REQUIRED, source, MessageFormat.format(
                            "The property \"{0}\" needs a value.", definition.getName()), null));
                }
                continue;
            }
            validateValue(definition, value, source).ifPresent(errors::add);
        }
        return errors;
    }

    /**
     * Checks a value that is not empty against its definition.
     */
    @NotNull
    public static Optional<APIErrorDetailDTO> validateValue(
            @NotNull final PropertyDefinitionDTO definition, @NotNull final Object value,
            @NotNull final String source) {
        final String name = definition.getName();
        return Optional.ofNullable(switch (definition.getType()) {
            case TEXT -> validateText(name, value, source, definition.getMaxLength() == null
                    ? PropertyLimits.MAX_TEXT_LENGTH : definition.getMaxLength());
            case TEXTAREA -> validateText(name, value, source, PropertyLimits.MAX_TEXTAREA_LENGTH);
            case URL -> validateUrl(name, value, source);
            case NUMBER, RANGE -> validateNumber(definition, value, source);
            case DATE -> validateDate(name, value, source);
            case CHECKBOX -> value instanceof Boolean ? null
                    : invalid(name, value, source, "yes or no");
            case COLOR -> value instanceof final String text && COLOR.matcher(text).matches()
                    ? null : invalid(name, value, source, "a color like #3b82f6");
            case SELECT -> validateOption(definition, value, source);
            case MULTI_SELECT -> validateOptions(definition, value, source);
        });
    }

    /**
     * Whether the value means that the property has no value.
     */
    public static boolean isEmpty(final Object value) {
        return value == null
                || value instanceof final String text && text.isBlank()
                || value instanceof final Collection<?> collection && collection.isEmpty();
    }

    /**
     * The value with numbers unified, see {@link #normalize}.
     */
    public static Object normalizeValue(final Object value) {
        if (value instanceof final Number number && !(value instanceof Integer)) {
            return normalizeNumber(new BigDecimal(number.toString()));
        }
        if (value instanceof final Collection<?> collection) {
            return collection.stream()
                    .map(PropertyValues::normalizeValue)
                    .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
        }
        if (value instanceof final Map<?, ?> map) {
            final Map<String, Object> normalized = new LinkedHashMap<>();
            map.forEach((key, item) -> normalized.put(String.valueOf(key), normalizeValue(item)));
            return normalized;
        }
        return value;
    }

    /**
     * The number as {@link BigDecimal}, or {@code null} if it is none.
     */
    public static BigDecimal toBigDecimal(final Object value) {
        if (value instanceof final BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof final Number number) {
            return new BigDecimal(number.toString());
        }
        return null;
    }

    private static Number normalizeNumber(final BigDecimal number) {
        if (number.signum() != 0 && number.stripTrailingZeros().scale() > 0) {
            return number.doubleValue();
        }
        final BigInteger integer = number.toBigInteger();
        if (integer.bitLength() < Integer.SIZE) {
            return integer.intValue();
        }
        if (integer.bitLength() < Long.SIZE) {
            return integer.longValue();
        }
        return integer;
    }

    private static APIErrorDetailDTO validateText(final String name, final Object value,
            final String source, final int maxLength) {
        if (!(value instanceof final String text)) {
            return invalid(name, value, source, "a text");
        }
        if (text.length() > maxLength) {
            return error(PROPERTY_TOO_LONG, source, MessageFormat.format(
                    "The value of \"{0}\" is longer than {1} characters.", name, maxLength), null);
        }
        return null;
    }

    private static APIErrorDetailDTO validateUrl(final String name, final Object value,
            final String source) {
        final APIErrorDetailDTO error = validateText(name, value, source,
                PropertyLimits.MAX_URL_LENGTH);
        if (error != null) {
            return error;
        }
        try {
            final URI uri = new URI((String) value);
            if (("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(
                    uri.getScheme())) && uri.getHost() != null) {
                return null;
            }
        } catch (final URISyntaxException e) {
            // reported below
        }
        return invalid(name, value, source, "an http or https URL");
    }

    private static APIErrorDetailDTO validateNumber(final PropertyDefinitionDTO definition,
            final Object value, final String source) {
        final BigDecimal number = toBigDecimal(value);
        if (number == null) {
            return invalid(definition.getName(), value, source, "a number");
        }
        if (definition.getMin() != null && number.compareTo(definition.getMin()) < 0
                || definition.getMax() != null && number.compareTo(definition.getMax()) > 0) {
            return error(PROPERTY_OUT_OF_RANGE, source, MessageFormat.format(
                    "The value of \"{0}\" is not between {1} and {2}.", definition.getName(),
                    definition.getMin() == null ? "-∞" : definition.getMin().toPlainString(),
                    definition.getMax() == null ? "∞" : definition.getMax().toPlainString()),
                    value);
        }
        return null;
    }

    private static APIErrorDetailDTO validateDate(final String name, final Object value,
            final String source) {
        if (value instanceof final String text) {
            try {
                LocalDate.parse(text);
                return null;
            } catch (final DateTimeParseException e) {
                // reported below
            }
        }
        return invalid(name, value, source, "a date (yyyy-MM-dd)");
    }

    private static APIErrorDetailDTO validateOption(final PropertyDefinitionDTO definition,
            final Object value, final String source) {
        if (!(value instanceof final String option)) {
            return invalid(definition.getName(), value, source, "an option");
        }
        return optionValues(definition).contains(option) ? null
                : unknownOption(definition.getName(), option, source);
    }

    private static APIErrorDetailDTO validateOptions(final PropertyDefinitionDTO definition,
            final Object value, final String source) {
        if (!(value instanceof final Collection<?> list)
                || !list.stream().allMatch(String.class::isInstance)) {
            return invalid(definition.getName(), value, source, "a list of options");
        }
        if (new HashSet<>(list).size() != list.size()) {
            return error(PROPERTY_VALUE_INVALID, source, MessageFormat.format(
                    "The value of \"{0}\" contains an option twice.", definition.getName()), value);
        }
        final Set<String> options = optionValues(definition);
        return list.stream()
                .map(String.class::cast)
                .filter(option -> !options.contains(option))
                .findFirst()
                .map(option -> unknownOption(definition.getName(), option, source))
                .orElse(null);
    }

    private static Set<String> optionValues(final PropertyDefinitionDTO definition) {
        final Set<String> values = new HashSet<>();
        if (definition.getOptions() != null) {
            definition.getOptions().stream()
                    .map(SelectOptionDTO::getValue)
                    .filter(Objects::nonNull)
                    .forEach(values::add);
        }
        return values;
    }

    private static APIErrorDetailDTO unknownOption(final String name, final String option,
            final String source) {
        return error(PROPERTY_OPTION_UNKNOWN, source, MessageFormat.format(
                "\"{0}\" is no option of \"{1}\".", option, name), option);
    }

    private static APIErrorDetailDTO invalid(final String name, final Object value,
            final String source, final String expected) {
        return error(PROPERTY_VALUE_INVALID, source, MessageFormat.format(
                "The value of \"{0}\" is not {1}.", name, expected), value);
    }

    static APIErrorDetailDTO error(final String errorCode, final String source,
            final String detail, final Object value) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source(source)
                .detail(detail)
                .value(value)
                .build();
    }
}
