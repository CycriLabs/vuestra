package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.util.UUID;

import jakarta.enterprise.context.Dependent;

import lombok.RequiredArgsConstructor;

import org.quartz.Job;
import org.quartz.JobExecutionContext;

import io.quarkus.arc.Unremovable;

/**
 * Quartz job of a schedule: starts the schedule's batch job when its trigger fires.
 */
@Unremovable
@Dependent
@RequiredArgsConstructor
public class BatchScheduleJob implements Job {
    private final BatchScheduleRunner runner;

    @Override
    public void execute(final JobExecutionContext context) {
        runner.fire(UUID.fromString(
                context.getMergedJobDataMap().getString(BatchScheduleTriggers.SCHEDULE_ID)));
    }
}
