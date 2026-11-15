package com.cycrilabs.vuestra.batch.processing.api.schedules.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Next times a cron expression fires, as a preview while editing a schedule.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BatchScheduleNextExecutionsDTO {
    private List<Instant> nextExecutions = new ArrayList<>();
}
