package com.cycrilabs.vuestra.batch.processing.core.jobs.control;

import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterDTO;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.InvalidBatchJobParametersException;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.properties.ext.control.PropertyValues;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;
import com.cycrilabs.vuestra.properties.ext.entity.SelectOptionDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Validates batch job parameter values against their {@link BatchJobParameterDTO definitions},
 * with the rules of property values, and converts them to the string job parameters of JBeret.
 */
public final class BatchJobParameterValues {
    private BatchJobParameterValues() {
    }

    /**
     * Resolves the parameters of an execution or schedule: rejects unknown parameters and
     * parameters that may not be set, applies the defaults and validates every value. Empty
     * values (missing, {@code null}, blank texts, empty lists) count as not given.
     *
     * @param job the job the parameters belong to
     * @param given the given values by parameter key, may be {@code null}
     * @param settable whether a parameter may be given, e.g. only schedulable ones for schedules
     * @param context describes where the values come from in messages, e.g.
     *         {@code "manual executions"}
     * @return the normalized values by parameter key, in the order of the definitions; parameters
     *         without a value are left out
     * @throws InvalidBatchJobParametersException with all problems found
     */
    public static Map<String, Object> resolve(final BatchJobDefinition job,
            final Map<String, ?> given, final Predicate<BatchJobParameterDTO> settable,
            final String context) {
        final Map<String, ?> values = given == null ? Map.of() : given;
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        for (final String key : values.keySet()) {
            final Optional<BatchJobParameterDTO> definition = find(job, key);
            if (definition.isEmpty()) {
                errors.add(error(key, MessageFormat.format(
                        "Job \"{0}\" has no parameter \"{1}\".", job.getJobName(), key)));
            } else if (!PropertyValues.isEmpty(values.get(key))
                    && !settable.test(definition.get())) {
                errors.add(error(key, MessageFormat.format(
                        "Parameter \"{0}\" cannot be set for {1}.", key, context)));
            }
        }

        final Map<String, Object> resolved = new LinkedHashMap<>();
        for (final BatchJobParameterDTO definition : job.getParameters()) {
            final Object givenValue = settable.test(definition)
                                      ? values.get(definition.getKey())
                                      : null;
            final Object value = PropertyValues.isEmpty(givenValue)
                                 ? definition.getDefaultValue()
                                 : givenValue;
            if (PropertyValues.isEmpty(value)) {
                if (definition.isRequired()) {
                    errors.add(error(definition.getKey(), MessageFormat.format(
                            "Parameter \"{0}\" is required.", definition.getKey())));
                }
                continue;
            }
            final Optional<APIErrorDetailDTO> error = validate(definition, value);
            if (error.isPresent()) {
                errors.add(error.get());
            } else {
                resolved.put(definition.getKey(), PropertyValues.normalizeValue(value));
            }
        }
        if (!errors.isEmpty()) {
            throw new InvalidBatchJobParametersException(errors);
        }
        return resolved;
    }

    /**
     * Validates a value that is not empty against the type, constraints and pattern of its
     * parameter.
     *
     * @return the problem, with the parameter as source, or empty if the value is valid
     */
    public static Optional<APIErrorDetailDTO> validate(final BatchJobParameterDTO definition,
            final Object value) {
        final String source = InvalidBatchJobParametersException.source(definition.getKey());
        final Optional<APIErrorDetailDTO> error = PropertyValues.validateValue(definition, value,
                source);
        if (error.isPresent() || definition.getPattern() == null
                || Pattern.compile(definition.getPattern()).matcher((String) value).matches()) {
            return error;
        }
        return Optional.of(InvalidBatchRequestException.detail(source, MessageFormat.format(
                "Parameter \"{0}\" must match the pattern \"{1}\".", definition.getKey(),
                definition.getPattern())));
    }

    /**
     * The string job parameters of JBeret for resolved values: numbers in plain notation, lists
     * joined by commas, everything else as its string.
     */
    public static Map<String, String> toJobParameters(final Map<String, ?> values) {
        final Map<String, String> parameters = new LinkedHashMap<>();
        values.forEach((key, value) -> parameters.put(key, toJobParameter(value)));
        return parameters;
    }

    private static String toJobParameter(final Object value) {
        if (value instanceof final Collection<?> list) {
            return list.stream().map(BatchJobParameterValues::toJobParameter)
                    .collect(Collectors.joining(","));
        }
        final BigDecimal number = PropertyValues.toBigDecimal(value);
        return number == null ? String.valueOf(value) : number.toPlainString();
    }

    /**
     * Checks that the parameter definitions of a job are consistent: valid job and parameter
     * keys, settings that fit the type, valid defaults and required parameters that can get a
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
        final List<String> keys = new ArrayList<>();
        for (final BatchJobParameterDTO parameter : job.getParameters()) {
            final String key = parameter.getKey();
            if (key == null || !key.matches("[a-zA-Z][a-zA-Z0-9_.-]*")) {
                errors.add(MessageFormat.format("Parameter key \"{0}\" is invalid.", key));
                continue;
            }
            if (keys.contains(key)) {
                errors.add(MessageFormat.format("Parameter \"{0}\" is defined twice.", key));
            }
            keys.add(key);
            if (parameter.getName() == null || parameter.getName().isBlank()) {
                errors.add(MessageFormat.format("Parameter \"{0}\" needs a name.", key));
            }
            if (parameter.getType() == null) {
                errors.add(MessageFormat.format("Parameter \"{0}\" needs a type.", key));
                continue;
            }
            errors.addAll(checkSettings(parameter));
            if (parameter.isRequired() && PropertyValues.isEmpty(parameter.getDefaultValue())
                    && (!parameter.isSchedulable() || !parameter.isManuallyChangeable())) {
                errors.add(MessageFormat.format(
                        "Required parameter \"{0}\" needs a default value if it cannot be set "
                                + "for every start.", key));
            }
        }
        return errors;
    }

    private static List<String> checkSettings(final BatchJobParameterDTO parameter) {
        final List<String> errors = new ArrayList<>();
        final String key = parameter.getKey();
        final PropertyType type = parameter.getType();
        if (!type.isNumeric() && (parameter.getMin() != null || parameter.getMax() != null
                || parameter.getStep() != null || parameter.getUnit() != null)) {
            errors.add(MessageFormat.format(
                    "Only NUMBER and RANGE parameters can have bounds, a step or a unit, but "
                            + "\"{0}\" is {1}.", key, type));
        }
        if (parameter.getMin() != null && parameter.getMax() != null
                && parameter.getMin().compareTo(parameter.getMax()) > 0) {
            errors.add(MessageFormat.format("The minimum of parameter \"{0}\" exceeds its maximum.",
                    key));
        }
        if (parameter.getStep() != null && parameter.getStep().signum() <= 0) {
            errors.add(MessageFormat.format("The step of parameter \"{0}\" must be positive.",
                    key));
        }
        if (type != PropertyType.TEXT
                && (parameter.getMaxLength() != null || parameter.getPattern() != null)) {
            errors.add(MessageFormat.format(
                    "Only TEXT parameters can have a maximum length or pattern, but \"{0}\" is "
                            + "{1}.", key, type));
        }
        if (parameter.getMaxLength() != null && parameter.getMaxLength().intValue() < 1) {
            errors.add(MessageFormat.format("Maximum length of parameter \"{0}\" must be positive.",
                    key));
        }
        if (parameter.getPattern() != null) {
            try {
                Pattern.compile(parameter.getPattern());
            } catch (final PatternSyntaxException e) {
                errors.add(MessageFormat.format("Pattern of parameter \"{0}\" is invalid: {1}",
                        key, e.getDescription()));
            }
        }
        errors.addAll(checkOptions(parameter));
        if (errors.isEmpty() && !PropertyValues.isEmpty(parameter.getDefaultValue())) {
            validate(parameter, parameter.getDefaultValue())
                    .map(error -> "Default value: " + error.getDetail())
                    .ifPresent(errors::add);
        }
        return errors;
    }

    private static List<String> checkOptions(final BatchJobParameterDTO parameter) {
        final String key = parameter.getKey();
        final List<SelectOptionDTO> options = parameter.getOptions() == null
                                              ? List.of()
                                              : parameter.getOptions();
        if (!parameter.getType().hasOptions()) {
            return options.isEmpty() ? List.of() : List.of(MessageFormat.format(
                    "Only SELECT and MULTI_SELECT parameters can have options, but \"{0}\" is "
                            + "{1}.", key, parameter.getType()));
        }
        final List<String> values = options.stream().map(SelectOptionDTO::getValue).toList();
        if (values.isEmpty() || values.stream().anyMatch(value -> value == null || value.isBlank())
                || options.stream().map(SelectOptionDTO::getLabel).anyMatch(Objects::isNull)
                || new HashSet<>(values).size() != values.size()) {
            return List.of(MessageFormat.format(
                    "Parameter \"{0}\" needs options with distinct values and labels.", key));
        }
        return List.of();
    }

    private static APIErrorDetailDTO error(final String key, final String message) {
        return InvalidBatchRequestException.detail(InvalidBatchJobParametersException.source(key),
                message);
    }

    private static Optional<BatchJobParameterDTO> find(final BatchJobDefinition job,
            final String key) {
        return job.getParameters()
                .stream()
                .filter(parameter -> parameter.getKey().equals(key))
                .findFirst();
    }
}
