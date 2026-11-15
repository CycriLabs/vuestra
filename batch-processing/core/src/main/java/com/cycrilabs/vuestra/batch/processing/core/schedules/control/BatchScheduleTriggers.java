package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.quartz.impl.matchers.GroupMatcher;

import io.quarkus.logging.Log;

import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;

/**
 * Keeps one Quartz job and cron trigger per enabled schedule, both named by the schedule id. The
 * Quartz job store is in the database of the schedules and joins the current transaction, so a
 * change of a schedule and of its trigger are committed or rolled back together.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchScheduleTriggers {
    /**
     * Group of the Quartz jobs and triggers of the schedules.
     */
    public static final String GROUP = "batch-schedules";
    /**
     * Key of the schedule id in the job data of the Quartz job.
     */
    public static final String SCHEDULE_ID = "scheduleId";

    private final Scheduler scheduler;

    /**
     * Creates, replaces or removes the trigger of a schedule to match it.
     */
    public void sync(final BatchSchedule schedule) {
        try {
            if (!schedule.isEnabled()) {
                remove(schedule.getId());
            } else if (!matches(schedule)) {
                scheduler.scheduleJob(createJob(schedule), Set.of(createTrigger(schedule)), true);
            }
        } catch (final SchedulerException e) {
            throw new IllegalStateException(
                    "Trigger of schedule " + schedule.getId() + " could not be updated.", e);
        }
    }

    /**
     * Removes the job and trigger of a schedule, if any.
     */
    public void remove(final UUID scheduleId) {
        try {
            scheduler.deleteJob(jobKey(scheduleId));
        } catch (final SchedulerException e) {
            throw new IllegalStateException(
                    "Trigger of schedule " + scheduleId + " could not be removed.", e);
        }
    }

    /**
     * Makes the triggers match the schedules: creates missing ones, replaces changed ones and
     * removes those of deleted or disabled schedules.
     *
     * @param schedules all schedules
     */
    public void reconcile(final List<BatchSchedule> schedules) {
        try {
            final Set<JobKey> obsolete = new HashSet<>(
                    scheduler.getJobKeys(GroupMatcher.jobGroupEquals(GROUP)));
            int changed = 0;
            for (final BatchSchedule schedule : schedules) {
                if (schedule.isEnabled()) {
                    obsolete.remove(jobKey(schedule.getId()));
                    if (!matches(schedule)) {
                        sync(schedule);
                        changed++;
                    }
                }
            }
            for (final JobKey key : obsolete) {
                scheduler.deleteJob(key);
            }
            if (changed > 0 || !obsolete.isEmpty()) {
                Log.infof("Reconciled the batch schedule triggers: %d created or updated, "
                        + "%d removed", Integer.valueOf(changed),
                        Integer.valueOf(obsolete.size()));
            }
        } catch (final SchedulerException e) {
            throw new IllegalStateException("Batch schedule triggers could not be reconciled.",
                    e);
        }
    }

    /**
     * Whether the trigger of an enabled schedule exists with its cron expression and time zone.
     */
    private boolean matches(final BatchSchedule schedule) throws SchedulerException {
        final Trigger trigger = scheduler.getTrigger(triggerKey(schedule.getId()));
        return trigger instanceof final CronTrigger cron
               && cron.getCronExpression().equals(schedule.getCronExpression())
               && cron.getTimeZone().getID().equals(schedule.getTimeZone());
    }

    private static JobDetail createJob(final BatchSchedule schedule) {
        return JobBuilder.newJob(BatchScheduleJob.class)
                .withIdentity(jobKey(schedule.getId()))
                .withDescription(schedule.getJobName())
                .usingJobData(SCHEDULE_ID, schedule.getId().toString())
                .build();
    }

    /**
     * A cron trigger that, after the application was down when it should have fired, fires once
     * as soon as possible and then continues as scheduled.
     */
    private static Trigger createTrigger(final BatchSchedule schedule) {
        return TriggerBuilder.newTrigger()
                .withIdentity(triggerKey(schedule.getId()))
                .forJob(jobKey(schedule.getId()))
                .withSchedule(CronScheduleBuilder
                        .cronSchedule(BatchScheduleCron.parse(schedule.getCronExpression(),
                                schedule.getTimeZone()))
                        .inTimeZone(TimeZone.getTimeZone(schedule.getTimeZone()))
                        .withMisfireHandlingInstructionFireAndProceed())
                .build();
    }

    private static JobKey jobKey(final UUID scheduleId) {
        return JobKey.jobKey(scheduleId.toString(), GROUP);
    }

    private static TriggerKey triggerKey(final UUID scheduleId) {
        return TriggerKey.triggerKey(scheduleId.toString(), GROUP);
    }
}
