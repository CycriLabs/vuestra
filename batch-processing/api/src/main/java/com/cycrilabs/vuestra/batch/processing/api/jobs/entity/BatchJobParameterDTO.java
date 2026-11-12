package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Parameter of a batch job as shown to clients; see {@link BatchJobParameterDefinition}.
 */
@Getter
@Setter
@NoArgsConstructor
public class BatchJobParameterDTO {
    private String name;
    private String label;
    private String description;
    private BatchJobParameterType type;
    private boolean required;
    private String defaultValue;
    private String min;
    private String max;
    private Integer maxLength;
    private String pattern;
    private List<String> allowedValues = new ArrayList<>();
    private boolean schedulable;
    private boolean manuallyChangeable;
}
