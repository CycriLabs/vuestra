package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

import com.cycrilabs.vuestra.properties.ext.entity.PropertyDefinitionDTO;
import com.cycrilabs.vuestra.properties.ext.entity.PropertyType;

import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

/**
 * Parameter of a batch job: a property definition whose {@code key} is the name of the
 * parameter, e.g. {@code startDate}, and whose {@code name} is the label shown in forms. Values
 * are given like property values (texts, numbers, booleans, ISO dates and lists of option
 * values); the job reads them from the string job parameters of its execution, lists joined by
 * commas.
 */
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class BatchJobParameterDTO extends PropertyDefinitionDTO {
    /**
     * Regular expression that {@link PropertyType#TEXT} values must match completely.
     */
    private String pattern;
    /**
     * Whether schedules can set the parameter; otherwise scheduled executions use the default.
     */
    @Builder.Default
    private boolean schedulable = true;
    /**
     * Whether a manual start can set the parameter; otherwise manual executions use the default.
     */
    @Builder.Default
    private boolean manuallyChangeable = true;
}
