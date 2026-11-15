package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobParameterDefinition;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;
import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.InvalidBatchJobParametersException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Converts and validates batch job parameter values against their
 * {@link BatchJobParameterDefinition}.
 */
public final class BatchJobParameterValues {
    private BatchJobParameterValues() {
    }

    /**
     * Resolves the parameters of an execution or schedule: rejects unknown parameters and
     * parameters that may not be set, applies the defaults and validates every value. Blank values
     * count as not given.
     *
     * @param job the job the parameters belong to
     * @param given the given values by parameter name, may be {@code null}
     * @param settable whether a parameter may be given, e.g. only schedulable ones for schedules
     * @param context describes where the values come from in messages, e.g.
     *         {@code "manual executions"}
     * @return the normalized values by parameter name, in the order of the definitions; parameters
     *         without a value are left out
     * @throws InvalidBatchJobParametersException with all problems found
     */
    public static Map<String, String> resolve(final BatchJobDefinition job,
            final Map<String, String> given,
            final Predicate<BatchJobParameterDefinition> settable, final String context) {
        final Map<String, String> values = given == null ? Map.of() : given;
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        for (final String name : values.keySet()) {
            final Optional<BatchJobParameterDefinition> definition = find(job, name);
            if (definition.isEmpty()) {
                errors.add(error(name, MessageFormat.format(
                        "Job \"{0}\" has no parameter \"{1}\".", job.getJobName(), name)));
            } else if (!isBlank(values.get(name)) && !settable.test(definition.get())) {
                errors.add(error(name, MessageFormat.format(
                        "Parameter \"{0}\" cannot be set for {1}.", name, context)));
            }
        }

        final Map<String, String> resolved = new LinkedHashMap<>();
        for (final BatchJobParameterDefinition definition : job.getParameters()) {
            final String givenValue = settable.test(definition)
                                      ? values.get(definition.getName())
                                      : null;
            final String value = isBlank(givenValue) ? definition.getDefaultValue() : givenValue;
            if (isBlank(value)) {
                if (definition.isRequired()) {
                    errors.add(error(definition.getName(), MessageFormat.format(
                            "Parameter \"{0}\" is required.", definition.getName())));
                }
                continue;
            }
            final Optional<String> error = validate(definition, value);
            if (error.isPresent()) {
                errors.add(error(definition.getName(), error.get()));
            } else {
                resolved.put(definition.getName(), normalize(definition.getType(), value));
            }
        }
        if (!errors.isEmpty()) {
            throw new InvalidBatchJobParametersException(errors);
        }
        return resolved;
    }

    /**
     * Validates a non-blank value against the type and constraints of its parameter.
     *
     * @return the problem, or empty if the value is valid
     */
    public static Optional<String> validate(final BatchJobParameterDefinition definition,
            final String value) {
        final Comparable<Object> converted;
        try {
            converted = convert(definition.getType(), value);
        } catch (final IllegalArgumentException | DateTimeParseException e) {
            return Optional.of(MessageFormat.format(
                    "Parameter \"{0}\" must be {1}, but is \"{2}\".", definition.getName(),
                    describe(definition.getType()), value));
        }
        if (definition.getMin() != null
                && converted.compareTo(convert(definition.getType(), definition.getMin())) < 0) {
            return Optional.of(MessageFormat.format("Parameter \"{0}\" must be at least {1}.",
                    definition.getName(), definition.getMin()));
        }
        if (definition.getMax() != null
                && converted.compareTo(convert(definition.getType(), definition.getMax())) > 0) {
            return Optional.of(MessageFormat.format("Parameter \"{0}\" must be at most {1}.",
                    definition.getName(), definition.getMax()));
        }
        if (definition.getMaxLength() != null
                && value.length() > definition.getMaxLength().intValue()) {
            return Optional.of(MessageFormat.format(
                    "Parameter \"{0}\" must have at most {1} characters.", definition.getName(),
                    definition.getMaxLength()));
        }
        if (definition.getPattern() != null
                && !Pattern.compile(definition.getPattern()).matcher(value).matches()) {
            return Optional.of(MessageFormat.format(
                    "Parameter \"{0}\" must match the pattern \"{1}\".", definition.getName(),
                    definition.getPattern()));
        }
        if (!definition.getAllowedValues().isEmpty()
                && !definition.getAllowedValues().contains(value)) {
            return Optional.of(MessageFormat.format("Parameter \"{0}\" must be one of {1}.",
                    definition.getName(), String.join(", ", definition.getAllowedValues())));
        }
        return Optional.empty();
    }

    /**
     * Converts a value to the Java type of its parameter type: {@link String}, {@link Integer},
     * {@link BigDecimal}, {@link Boolean}, {@link LocalDate} or {@link Instant}.
     *
     * @throws IllegalArgumentException if the value does not have the format of the type
     */
    @SuppressWarnings("unchecked")
    public static Comparable<Object> convert(final BatchJobParameterType type,
            final String value) {
        final Comparable<?> converted = switch (type) {
            case STRING -> value;
            case INTEGER -> Integer.valueOf(value.trim());
            case DECIMAL -> new BigDecimal(value.trim());
            case BOOLEAN -> parseBoolean(value.trim());
            case DATE -> LocalDate.parse(value.trim());
            case DATETIME -> parseInstant(value.trim());
        };
        return (Comparable<Object>) converted;
    }

    /**
     * Brings a valid value into the canonical string format of its type, e.g. {@code 1.50} stays
     * {@code 1.50}, {@code TRUE} becomes {@code true} and {@code 2026-11-12T09:00:00+01:00}
     * becomes {@code 2026-11-12T08:00:00Z}.
     */
    public static String normalize(final BatchJobParameterType type, final String value) {
        return switch (type) {
            case STRING -> value;
            case DECIMAL -> ((BigDecimal) (Object) convert(type, value)).toPlainString();
            default -> convert(type, value).toString();
        };
    }

    /**
     * Checks that the parameter definitions of a job are consistent: valid job and parameter
     * names, constraints and defaults that fit the type, and required parameters that can get a
     * value on every kind of start.
     *
     * @return the problems found, empty if the definition is valid
     */
    public static List<String> check(final BatchJobDefinition job) {
        final List<String> errors = new ArrayList<>();
        if (!job.getJobName().matches("[a-z0-9]+(-[a-z0-9]+)*")) {
            errors.add(MessageFormat.format("Job name \"{0}\" must be kebab case.",
                    job.getJobName()));
        }
        if (job.getDisplayName().isBlank()) {
            errors.add("The display name must not be blank.");
        }
        final List<String> names = new ArrayList<>();
        for (final BatchJobParameterDefinition parameter : job.getParameters()) {
            final String name = parameter.getName();
            if (!name.matches("[a-zA-Z][a-zA-Z0-9_.-]*")) {
                errors.add(MessageFormat.format("Parameter name \"{0}\" is invalid.", name));
            }
            if (names.contains(name)) {
                errors.add(MessageFormat.format("Parameter \"{0}\" is defined twice.", name));
            }
            names.add(name);
            errors.addAll(checkConstraints(parameter));
            if (parameter.isRequired() && parameter.getDefaultValue() == null
                    && (!parameter.isSchedulable() || !parameter.isManuallyChangeable())) {
                errors.add(MessageFormat.format(
                        "Required parameter \"{0}\" needs a default value if it cannot be set "
                                + "for every start.", name));
            }
        }
        return errors;
    }

    private static List<String> checkConstraints(final BatchJobParameterDefinition parameter) {
        final List<String> errors = new ArrayList<>();
        final String name = parameter.getName();
        final BatchJobParameterType type = parameter.getType();
        final boolean comparable = type != BatchJobParameterType.STRING
                && type != BatchJobParameterType.BOOLEAN;
        if (!comparable && (parameter.getMin() != null || parameter.getMax() != null)) {
            errors.add(MessageFormat.format("Parameter \"{0}\" of type {1} cannot have bounds.",
                    name, type));
        }
        if (type != BatchJobParameterType.STRING && (parameter.getMaxLength() != null
                || parameter.getPattern() != null || !parameter.getAllowedValues().isEmpty())) {
            errors.add(MessageFormat.format(
                    "Only parameters of type STRING can have a maximum length, pattern or allowed "
                            + "values, but \"{0}\" is {1}.", name, type));
        }
        if (comparable) {
            for (final String bound : new String[] { parameter.getMin(), parameter.getMax() }) {
                if (bound != null && !isConvertible(type, bound)) {
                    errors.add(MessageFormat.format(
                            "Bound \"{0}\" of parameter \"{1}\" is not {2}.", bound, name,
                            describe(type)));
                }
            }
        }
        if (parameter.getMaxLength() != null && parameter.getMaxLength().intValue() < 1) {
            errors.add(MessageFormat.format("Maximum length of parameter \"{0}\" must be positive.",
                    name));
        }
        if (parameter.getPattern() != null) {
            try {
                Pattern.compile(parameter.getPattern());
            } catch (final PatternSyntaxException e) {
                errors.add(MessageFormat.format("Pattern of parameter \"{0}\" is invalid: {1}",
                        name, e.getDescription()));
            }
        }
        if (errors.isEmpty() && parameter.getDefaultValue() != null) {
            validate(parameter, parameter.getDefaultValue())
                    .map(error -> "Default value: " + error)
                    .ifPresent(errors::add);
        }
        return errors;
    }

    private static boolean isConvertible(final BatchJobParameterType type, final String value) {
        try {
            convert(type, value);
            return true;
        } catch (final IllegalArgumentException | DateTimeParseException e) {
            return false;
        }
    }

    private static APIErrorDetailDTO error(final String parameterName, final String message) {
        return InvalidBatchRequestException.detail(
                InvalidBatchJobParametersException.source(parameterName), message);
    }

    private static Optional<BatchJobParameterDefinition> find(final BatchJobDefinition job,
            final String name) {
        return job.getParameters()
                .stream()
                .filter(parameter -> parameter.getName().equals(name))
                .findFirst();
    }

    private static Boolean parseBoolean(final String value) {
        if ("true".equalsIgnoreCase(value)) {
            return Boolean.TRUE;
        }
        if ("false".equalsIgnoreCase(value)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("Not a boolean: " + value);
    }

    private static Instant parseInstant(final String value) {
        try {
            return Instant.parse(value);
        } catch (final DateTimeParseException e) {
            return OffsetDateTime.parse(value).toInstant();
        }
    }

    private static String describe(final BatchJobParameterType type) {
        return switch (type) {
            case STRING -> "a text";
            case INTEGER -> "an integer";
            case DECIMAL -> "a decimal number";
            case BOOLEAN -> "true or false";
            case DATE -> "a date (YYYY-MM-DD)";
            case DATETIME -> "a date-time (ISO 8601 with offset)";
        };
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }
}
