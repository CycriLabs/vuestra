package com.cycrilabs.vuestra.batch.processing.core.schedules.boundary;

import java.text.MessageFormat;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionSource;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.batch.processing.api.schedules.boundary.BatchSchedulesService;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchScheduleNextExecutionsDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.BatchSchedulesFilterDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.CreateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.api.schedules.entity.UpdateBatchScheduleDTO;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository;
import com.cycrilabs.vuestra.batch.processing.core.executions.boundary.BatchExecutionsRepository.ExecutionRow;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchExecutionAssembler;
import com.cycrilabs.vuestra.batch.processing.core.executions.control.BatchJobLauncher;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobRegistry;
import com.cycrilabs.vuestra.batch.processing.core.schedules.control.BatchScheduleCron;
import com.cycrilabs.vuestra.batch.processing.core.schedules.control.BatchScheduleMapper;
import com.cycrilabs.vuestra.batch.processing.core.schedules.control.BatchScheduleTriggers;
import com.cycrilabs.vuestra.batch.processing.core.schedules.control.BatchSchedules;
import com.cycrilabs.vuestra.batch.processing.core.schedules.entity.BatchSchedule;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

@RequiredArgsConstructor
@ApplicationScoped
public class BatchSchedulesServiceImpl implements BatchSchedulesService {
    private static final int MAX_NAME_LENGTH = 255;
    private static final int MAX_NEXT_EXECUTIONS = 10;

    private final BatchSchedulesRepository repository;
    private final BatchScheduleMapper mapper;
    private final BatchScheduleTriggers triggers;
    private final BatchJobRegistry registry;
    private final BatchJobLauncher launcher;
    private final BatchExecutionsRepository executionsRepository;
    private final BatchExecutionAssembler executionAssembler;
    private final AuthenticatedUser authenticatedUser;

    @Override
    public ListDTO<BatchScheduleDTO> read(final BatchSchedulesFilterDTO filter) {
        final Map<UUID, ExecutionRow> lastExecutions =
                executionsRepository.findLastExecutionPerSchedule();
        final List<BatchScheduleDTO> schedules = repository.findByFilter(filter)
                .stream()
                .map(schedule -> toDTO(schedule, lastExecutions.get(schedule.getId())))
                .toList();
        return new ListDTO<>(schedules, Long.valueOf(schedules.size()));
    }

    @Override
    public BatchScheduleDTO read(final UUID id) throws DataNotFoundException {
        return toDTO(find(id));
    }

    @Override
    public BatchScheduleNextExecutionsDTO nextExecutions(final String cronExpression,
            final String timeZone, final int count) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>(
                BatchScheduleCron.validate(cronExpression, timeZone));
        if (count < 1 || count > MAX_NEXT_EXECUTIONS) {
            errors.add(InvalidBatchRequestException.detail("count", MessageFormat.format(
                    "The count must be between 1 and {0}.",
                    String.valueOf(MAX_NEXT_EXECUTIONS))));
        }
        if (!errors.isEmpty()) {
            throw new InvalidBatchRequestException(errors);
        }
        return new BatchScheduleNextExecutionsDTO(BatchScheduleCron.nextExecutions(
                cronExpression, timeZone, Instant.now(), count));
    }

    @Override
    public void validateCreate(final CreateBatchScheduleDTO request) {
        check(request, request.getJobName(), findJob(request));
    }

    @Override
    @Transactional
    public BatchScheduleDTO create(final CreateBatchScheduleDTO request) {
        final BatchSchedule schedule = new BatchSchedule();
        schedule.setJobName(request.getJobName());
        schedule.setCreator(authenticatedUser.getPreferredUsername());
        apply(schedule, request, check(request, request.getJobName(), findJob(request)));
        repository.persist(schedule);
        triggers.sync(schedule);
        return toDTO(schedule);
    }

    @Override
    public void validateUpdate(final UUID id, final UpdateBatchScheduleDTO request)
            throws DataNotFoundException {
        final BatchSchedule schedule = find(id);
        check(request, schedule.getJobName(), findJob(schedule));
    }

    @Override
    @Transactional
    public BatchScheduleDTO update(final UUID id, final UpdateBatchScheduleDTO request)
            throws DataNotFoundException {
        final BatchSchedule schedule = find(id);
        apply(schedule, request, check(request, schedule.getJobName(), findJob(schedule)));
        triggers.sync(schedule);
        return toDTO(schedule);
    }

    @Override
    public void validateExists(final UUID id) throws DataNotFoundException {
        find(id);
    }

    @Override
    @Transactional
    public void delete(final UUID id) throws DataNotFoundException {
        repository.remove(find(id));
        triggers.remove(id);
    }

    @Override
    @Transactional
    public BatchScheduleDTO setEnabled(final UUID id, final boolean enabled)
            throws DataNotFoundException {
        final BatchSchedule schedule = find(id);
        schedule.setEnabled(enabled);
        triggers.sync(schedule);
        return toDTO(schedule);
    }

    @Override
    public void validateExecute(final UUID id) throws DataNotFoundException {
        prepareExecution(find(id));
    }

    @Override
    public BatchExecutionDTO execute(final UUID id) throws DataNotFoundException {
        final BatchSchedule schedule = find(id);
        final Map<String, String> parameters = prepareExecution(schedule);
        final long executionId = launcher.start(schedule.getJobName(), parameters,
                new BatchJobLauncher.Origin(BatchExecutionSource.MANUAL, id,
                        authenticatedUser.getPreferredUsername(), null));
        return executionsRepository.findExecution(executionId)
                .map(executionAssembler::toDTO)
                .orElseThrow(() -> new IllegalStateException(
                        "Started execution " + executionId + " not found."));
    }

    /**
     * Resolves the parameters of a schedule's job and checks that the job may start now.
     */
    private Map<String, String> prepareExecution(final BatchSchedule schedule) {
        final BatchJobDefinition definition = findJob(schedule).orElseThrow(
                () -> new InvalidBatchRequestException(jobGone(schedule.getJobName())));
        final Map<String, String> parameters = BatchSchedules.resolveParameters(definition,
                schedule.getParameters());
        launcher.checkNotRunning(definition);
        return parameters;
    }

    /**
     * Checks a schedule against its job.
     *
     * @param jobName the name of the job of the schedule
     * @param job the job of the schedule, empty if it is not in the catalog
     * @return the parameter values to store
     * @throws InvalidBatchRequestException with one detail per problem
     */
    private static Map<String, Object> check(final UpdateBatchScheduleDTO request,
            final String jobName, final Optional<BatchJobDefinition> job) {
        final List<APIErrorDetailDTO> errors = new ArrayList<>();
        if (request.getName() == null || request.getName().isBlank()) {
            errors.add(InvalidBatchRequestException.detail("name", "The name is required."));
        } else if (request.getName().length() > MAX_NAME_LENGTH) {
            errors.add(InvalidBatchRequestException.detail("name", MessageFormat.format(
                    "The name must have at most {0} characters.",
                    String.valueOf(MAX_NAME_LENGTH))));
        }
        if (jobName == null || jobName.isBlank()) {
            errors.add(InvalidBatchRequestException.detail("jobName", "The job is required."));
        } else if (job.isEmpty()) {
            errors.add(InvalidBatchRequestException.detail("jobName", request
                    instanceof CreateBatchScheduleDTO
                    ? MessageFormat.format("No batch job \"{0}\" found.", jobName)
                    : jobGone(jobName)));
        }
        errors.addAll(BatchScheduleCron.validate(request.getCronExpression(),
                request.getTimeZone()));
        Map<String, Object> parameters = Map.of();
        if (job.isPresent()) {
            try {
                parameters = BatchSchedules.storedParameters(job.get(), request.getParameters());
            } catch (final InvalidBatchRequestException e) {
                errors.addAll(e.getDetails());
            }
        }
        if (!errors.isEmpty()) {
            throw new InvalidBatchRequestException(errors);
        }
        return parameters;
    }

    private static void apply(final BatchSchedule schedule, final UpdateBatchScheduleDTO request,
            final Map<String, Object> parameters) {
        schedule.setName(request.getName().strip());
        schedule.setCronExpression(request.getCronExpression().strip());
        schedule.setTimeZone(request.getTimeZone().strip());
        schedule.setEnabled(request.isEnabled());
        schedule.setParameters(new HashMap<>(parameters));
    }

    private BatchScheduleDTO toDTO(final BatchSchedule schedule) {
        return toDTO(schedule,
                executionsRepository.findLastExecutionOfSchedule(schedule.getId()).orElse(null));
    }

    private BatchScheduleDTO toDTO(final BatchSchedule schedule, final ExecutionRow last) {
        final BatchScheduleDTO dto = mapper.toDTO(schedule);
        dto.setJobDisplayName(executionAssembler.displayName(schedule.getJobName()));
        if (schedule.isEnabled()) {
            dto.setNextExecutionAt(BatchScheduleCron.nextExecution(schedule.getCronExpression(),
                    schedule.getTimeZone(), Instant.now()).orElse(null));
        }
        if (last != null) {
            dto.setLastExecution(executionAssembler.toDTO(last));
        }
        return dto;
    }

    private BatchSchedule find(final UUID id) throws DataNotFoundException {
        return repository.find(id)
                .orElseThrow(() -> new DataNotFoundException(
                        MessageFormat.format("No batch schedule {0} found.", id)));
    }

    private Optional<BatchJobDefinition> findJob(final CreateBatchScheduleDTO request) {
        return request.getJobName() == null
               ? Optional.empty()
               : registry.findDefinition(request.getJobName());
    }

    private Optional<BatchJobDefinition> findJob(final BatchSchedule schedule) {
        return registry.findDefinition(schedule.getJobName());
    }

    private static String jobGone(final String jobName) {
        return MessageFormat.format("Job \"{0}\" is no longer in the catalog.", jobName);
    }
}
