package com.cycrilabs.vuestra.batch.processing.api.schedules.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * New schedule of a batch job.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateBatchScheduleDTO extends UpdateBatchScheduleDTO {
    private String jobName;
}
