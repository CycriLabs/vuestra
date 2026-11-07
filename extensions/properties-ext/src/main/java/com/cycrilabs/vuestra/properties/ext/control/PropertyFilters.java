package com.cycrilabs.vuestra.properties.ext.control;

import static com.cycrilabs.vuestra.properties.ext.control.PropertyValues.error;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Filters on property values, given as query parameters {@code prop.<key>=<value>}:
 * <ul>
 *     <li>{@code CHECKBOX}: {@code true} or {@code false}; a missing value counts as
 *     {@code false}</li>
 *     <li>{@code SELECT}: option values separated by commas; the value is one of them</li>
 *     <li>{@code MULTI_SELECT}: option values separated by commas; the value contains one of
 *     them</li>
 *     <li>{@code NUMBER}, {@code RANGE}, {@code DATE}: {@code min..max}, where either side may be
 *     left out, or a single value</li>
 *     <li>texts, URLs and colors: the value contains the text, ignoring case</li>
 * </ul>
 * Parameters of unknown keys and empty filters are ignored. Matching happens in memory.
 */
public final class PropertyFilters {
    public static final String PREFIX = "prop.";
    public static final String PROPERTY_FILTER_INVALID = "PROPERTY_FILTER_INVALID";

    private static final String RANGE_SEPARATOR = "..";

    private final List<Filter> filters;
    private final List<APIErrorDetailDTO> errors;

    private record Filter(String key, Predicate<Object> predicate) {
    }

    private PropertyFilters(final List<Filter> filters, final List<APIErrorDetailDTO> errors) {
        this.filters = filters;
        this.errors = errors;
    }

    /**
     * Reads the filters from the query parameters; other parameters are ignored.
     *
     * @param parameters
     *         query parameters with their first value
     */
    @NotNull
    public static PropertyFilters parse(
            @NotNull final Collection<PropertyDefinitionDTO> definitions,
            @NotNull final Map<String, String> parameters) {
        final Map<String, PropertyDefinitionDTO> byKey = definitions.stream()
                .collect(Collectors.toMap(PropertyDefinitionDTO::getKey, Function.identity()));
        final List<Filter> filters = new ArrayList<>();
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        parameters.forEach((name, value) -> {
            if (!name.startsWith(PREFIX) || value == null || value.isBlank()) {
                return;
            }
            final PropertyDefinitionDTO definition = byKey.get(name.substring(PREFIX.length()));
            if (definition == null) {
                return;
            }
            try {
                filters.add(new Filter(definition.getKey(), predicate(definition, value.trim())));
            } catch (final IllegalArgumentException | DateTimeParseException e) {
                errors.add(error(PROPERTY_FILTER_INVALID, name, MessageFormat.format(
                        "\"{0}\" is no valid filter of \"{1}\".", value, definition.getName()),
                        value));
            }
        });
        return new PropertyFilters(filters, errors);
    }

    /**
     * Invalid filters, e.g. a text for a number.
     */
    @NotNull
    public List<APIErrorDetailDTO> errors() {
        return errors;
    }

    /**
     * Whether no filter applies.
     */
    public boolean isEmpty() {
        return filters.isEmpty();
    }

    /**
     * Whether the values pass all filters.
     */
    public boolean matches(final Map<String, ?> values) {
        return filters.stream().allMatch(filter -> filter.predicate().test(
                values == null ? null : values.get(filter.key())));
    }

    private static Predicate<Object> predicate(final PropertyDefinitionDTO definition,
            final String filter) {
        return switch (definition.getType()) {
            case CHECKBOX -> {
                if (!"true".equals(filter) && !"false".equals(filter)) {
                    throw new IllegalArgumentException(filter);
                }
                final boolean expected = Boolean.parseBoolean(filter);
                yield value -> Boolean.TRUE.equals(value) == expected;
            }
            case SELECT -> {
                final Set<String> options = options(filter);
                yield options::contains;
            }
            case MULTI_SELECT -> {
                final Set<String> options = options(filter);
                yield value -> value instanceof final Collection<?> list
                        && list.stream().anyMatch(options::contains);
            }
            case NUMBER, RANGE -> range(filter, BigDecimal::new, PropertyValues::toBigDecimal);
            case DATE -> range(filter, LocalDate::parse,
                    value -> value instanceof final String text ? parseDate(text) : null);
            case TEXT, TEXTAREA, URL, COLOR -> {
                final String text = filter.toLowerCase(Locale.ROOT);
                yield value -> value instanceof final String string
                        && string.toLowerCase(Locale.ROOT).contains(text);
            }
        };
    }

    private static Set<String> options(final String filter) {
        return Arrays.stream(filter.split(","))
                .map(String::trim)
                .filter(option -> !option.isEmpty())
                .collect(Collectors.toSet());
    }

    /**
     * A range {@code min..max} with optional sides, or a single value.
     */
    private static <T extends Comparable<? super T>> Predicate<Object> range(final String filter,
            final Function<String, T> parse, final Function<Object, T> read) {
        final int separator = filter.indexOf(RANGE_SEPARATOR);
        final T min;
        final T max;
        if (separator < 0) {
            min = parse.apply(filter);
            max = min;
        } else {
            final String from = filter.substring(0, separator).trim();
            final String until = filter.substring(separator + RANGE_SEPARATOR.length()).trim();
            min = from.isEmpty() ? null : parse.apply(from);
            max = until.isEmpty() ? null : parse.apply(until);
        }
        return value -> {
            final T actual = read.apply(value);
            return actual != null
                    && (min == null || actual.compareTo(min) >= 0)
                    && (max == null || actual.compareTo(max) <= 0);
        };
    }

    private static LocalDate parseDate(final String text) {
        try {
            return LocalDate.parse(text);
        } catch (final DateTimeParseException e) {
            return null;
        }
    }
}
