package com.cycrilabs.vuestra.batch.processing.core.jobs.boundary;

import java.text.MessageFormat;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.BatchJobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.BatchJobDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository.ExecutionRow;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchExecutionAssembler;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobMapper;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.core.schedules.boundary.BatchSchedulesRepository;
import com.cycrilabs.vuestra.batch.processing.core.schedules.control.BatchScheduleCron;
import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@ApplicationScoped
public class BatchJobsServiceImpl implements BatchJobsService {
    private final BatchJobRegistry registry;
    private final BatchJobMapper mapper;
    private final BatchExecutionsRepository executionsRepository;
    private final BatchExecutionAssembler executionAssembler;
    private final BatchSchedulesRepository schedulesRepository;

    @Override
    public List<BatchJobDTO> read() {
        final Map<String, ExecutionRow> lastExecutions =
                executionsRepository.findLastExecutionPerJob();
        final Map<String, List<BatchSchedule>> schedules = schedulesByJob(null);
        return registry.definitions()
                .stream()
                .map(definition -> toDTO(definition, lastExecutions, schedules))
                .toList();
    }

    @Override
    public BatchJobDTO read(final String jobName) throws DataNotFoundException {
        return registry.findDefinition(jobName)
                .map(definition -> toDTO(definition,
                        executionsRepository.findLastExecutionPerJob(),
                        schedulesByJob(jobName)))
                .orElseThrow(() -> new DataNotFoundException(
                        MessageFormat.format("No batch job \"{0}\" found.", jobName)));
    }

    private Map<String, List<BatchSchedule>> schedulesByJob(final String jobName) {
        return schedulesRepository.findByFilter(BatchSchedulesFilterDTO.builder()
                        .jobName(jobName)
                        .build())
                .stream()
                .collect(Collectors.groupingBy(BatchSchedule::getJobName));
    }

    private BatchJobDTO toDTO(final BatchJobDefinition definition,
            final Map<String, ExecutionRow> lastExecutions,
            final Map<String, List<BatchSchedule>> schedulesByJob) {
        final BatchJobDTO dto = mapper.toDTO(definition);
        final ExecutionRow last = lastExecutions.get(definition.getJobName());
        if (last != null) {
            dto.setLastExecution(executionAssembler.toDTO(last));
        }
        final List<BatchSchedule> schedules =
                schedulesByJob.getOrDefault(definition.getJobName(), List.of());
        final List<BatchSchedule> enabled = schedules.stream()
                .filter(BatchSchedule::isEnabled)
                .toList();
        final Instant now = Instant.now();
        dto.setScheduleCount(schedules.size());
        dto.setEnabledScheduleCount(enabled.size());
        dto.setNextExecutionAt(enabled.stream()
                .map(schedule -> BatchScheduleCron.nextExecution(schedule.getCronExpression(),
                        schedule.getTimeZone(), now))
                .flatMap(Optional::stream)
                .min(Comparator.naturalOrder())
                .orElse(null));
        return dto;
    }
}
