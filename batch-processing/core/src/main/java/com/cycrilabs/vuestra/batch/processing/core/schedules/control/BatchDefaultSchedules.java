package com.cycrilabs.vuestra.batch.processing.core.schedules.control;

import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import io.quarkus.logging.Log;
import io.quarkus.runtime.StartupEvent;

import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefaultSchedule;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.batch.processing.core.schedules.boundary.BatchSchedulesRepository;
import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Creates the default schedule of each job once, when the job is first registered. Afterwards
 * the users manage the schedules; a deleted default schedule is not created again.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class BatchDefaultSchedules {
    private final BatchJobRegistry registry;
    private final BatchSchedulesRepository repository;
    private final BatchScheduleTriggers triggers;

    @Transactional
    void create(@Observes final StartupEvent event) {
        repository.lockDefaultSchedules();
        for (final BatchJobDefinition definition : registry.definitions()) {
            final BatchJobDefaultSchedule defaults = definition.getDefaultSchedule();
            if (defaults == null || repository.hasDefaultSchedule(definition.getJobName())) {
                continue;
            }
            final List<APIErrorDetailDTO> errors = BatchScheduleCron.validate(
                    defaults.getCronExpression(), defaults.getTimeZone());
            if (!errors.isEmpty()) {
                Log.errorf("Default schedule of job \"%s\" is invalid and was not created: %s",
                        definition.getJobName(), errors.stream()
                                .map(APIErrorDetailDTO::getDetail)
                                .toList());
                continue;
            }
            final BatchSchedule schedule = new BatchSchedule();
            schedule.setName(definition.getDisplayName());
            schedule.setJobName(definition.getJobName());
            schedule.setCronExpression(defaults.getCronExpression());
            schedule.setTimeZone(defaults.getTimeZone());
            schedule.setEnabled(defaults.isEnabled());
            schedule.setParameters(Map.of());
            repository.persist(schedule);
            repository.recordDefaultSchedule(definition.getJobName(), schedule.getId());
            triggers.sync(schedule);
            Log.infof("Created the %s default schedule of job \"%s\": %s (%s)",
                    defaults.isEnabled() ? "enabled" : "disabled", definition.getJobName(),
                    defaults.getCronExpression(), defaults.getTimeZone());
        }
    }
}
