package com.cycrilabs.vuestra.batch.processing.core.jobs.entity;

import java.util.List;

import lombok.Builder;
import lombok.NonNull;
import lombok.Singular;
import lombok.Value;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobParameterType;

/**
 * Describes an input parameter of a batch job. Started executions get only parameters that are
 * defined by their job; values are validated against the definition.
 */
@Value
@Builder
public class BatchJobParameterDefinition {
    /**
     * Name of the parameter, e.g. {@code startDate}.
     */
    @NonNull
    String name;
    /**
     * Label shown in forms.
     */
    @NonNull
    String label;
    String description;
    @NonNull
    BatchJobParameterType type;
    boolean required;
    /**
     * Value used if none is given, in the string format of the {@link #type}.
     */
    String defaultValue;
    /**
     * Inclusive lower bound of {@code INTEGER}, {@code DECIMAL}, {@code DATE} and {@code DATETIME}
     * values, in the string format of the {@link #type}.
     */
    String min;
    /**
     * Inclusive upper bound of {@code INTEGER}, {@code DECIMAL}, {@code DATE} and
     * {@code DATETIME} values, in the string format of the {@link #type}.
     */
    String max;
    /**
     * Maximum length of {@code STRING} values.
     */
    Integer maxLength;
    /**
     * Regular expression {@code STRING} values must match completely.
     */
    String pattern;
    /**
     * The only values a {@code STRING} parameter accepts; empty for any value.
     */
    @Singular
    List<String> allowedValues;
    /**
     * Whether schedules can set the parameter; otherwise scheduled executions use the default.
     */
    @Builder.Default
    boolean schedulable = true;
    /**
     * Whether a manual start can set the parameter; otherwise manual executions use the default.
     */
    @Builder.Default
    boolean manuallyChangeable = true;
}
