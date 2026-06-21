package com.cycrilabs.vuestra.timelogs.core.logs.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.ListMetaDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.UpdateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.core.logs.boundary.TimeLogRepository;
import com.cycrilabs.vuestra.timelogs.core.logs.entity.TimeLog;

/**
 * Controller for time log business logic.
 * Implements business logic and data transformation for time log operations.
 */
@RequiredArgsConstructor
@RequestScoped
public class TimeLogServiceImpl implements TimeLogService {
    private final TimeLogRepository repository;
    private final TimeLogMapper mapper;

    /**
     * Create a new time log entry.
     *
     * @param request the creation request
     * @return the created time log
     */
    @Override
    @Transactional
    public TimeLogDTO createTimeLog(final CreateTimeLogDTO request) {
        final TimeLog timeLog = mapper.fromDTO(request);
        repository.persist(timeLog);
        return mapper.toDTO(timeLog);
    }

    /**
     * Get a time log by ID.
     *
     * @param id the time log ID
     * @return the time log if found, null otherwise
     */
    @Override
    public TimeLogDTO getTimeLog(final UUID id) {
        final TimeLog entity = repository.findById(id);
        return entity != null ? mapper.toDTO(entity) : null;
    }

    /**
     * Update an existing time log.
     *
     * @param id the time log ID
     * @param request the update request
     * @return the updated time log if found, null otherwise
     */
    @Override
    @Transactional
    public TimeLogDTO updateTimeLog(final UUID id, final UpdateTimeLogDTO request) {
        final TimeLog timeLog = repository.findById(id);
        if (timeLog == null) {
            return null;
        }

        mapper.patchDTO(request, timeLog);
        repository.persist(timeLog);

        return mapper.toDTO(timeLog);
    }

    /**
     * Delete a time log.
     *
     * @param id the time log ID
     * @return true if deleted, false if not found
     */
    @Override
    @Transactional
    public boolean deleteTimeLog(final UUID id) {
        return repository.deleteById(id);
    }

    /**
     * Get time logs with optional filters.
     *
     * @param queryParams filter parameters
     * @return list of time logs
     */
    @Override
    public ListDTO<TimeLogDTO> getTimeLogs(final TimeLogRequestDTO queryParams) {
        final List<TimeLog> entities = repository.findByFilters(queryParams);
        final List<TimeLogDTO> timeLogs = entities.stream()
                .map(mapper::toDTO)
                .toList();

        // TODO: Implement proper pagination using queryParams.getPage() and queryParams.getSize()
        // For now, returning all results
        final ListDTO<TimeLogDTO> list = new ListDTO<>();
        list.setData(timeLogs);
        list.setMeta(new ListMetaDTO());
        return list;
    }
}
