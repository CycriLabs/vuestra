package com.cycrilabs.vuestra.batch.processing.api.schedules.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Filters the schedules; all given filters must match.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BatchSchedulesFilterDTO {
    private String jobName;
    private Boolean enabled;
}
