package com.cycrilabs.vuestra.timelogs.core.logs.control;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogSummaryService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogSummaryDTO;
import com.cycrilabs.vuestra.timelogs.core.logs.boundary.TimeLogRepository;
import com.cycrilabs.vuestra.timelogs.core.logs.entity.TimeLog;

/**
 * Controller for time log summary and reporting business logic.
 * Implements aggregation logic and summary calculations.
 */
@RequiredArgsConstructor
@RequestScoped
public class TimeLogSummaryServiceImpl implements TimeLogSummaryService {
    private final TimeLogRepository repository;
    private final TimeLogMapper mapper;

    /**
     * Get time log summary by user.
     *
     * @param userId the user ID
     * @param startDate filter by start date
     * @param endDate filter by end date
     * @return list of summaries grouped by business entity
     */
    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByUser(final String userId,
            final LocalDateTime startDate, final LocalDateTime endDate) {
        final TimeLogRequestDTO params = TimeLogRequestDTO.builder()
                .userId(userId)
                .startTime(startDate)
                .endTime(endDate)
                .build();

        final List<TimeLog> timeLogs = repository.findByFilters(params);
        final List<TimeLogSummaryDTO> list = timeLogs.stream()
                .map(mapper::toDTO)
                .collect(Collectors.groupingBy(TimeLogDTO::getBusinessType))
                .entrySet()
                .stream()
                .map(entry -> createSummary(entry.getValue(), userId, entry.getKey(), null,
                        null, startDate,
                        endDate))
                .toList();
        return new ListDTO<>(list, Long.valueOf(list.size()));
    }

    /**
     * Get time log summary by business entity.
     *
     * @param businessIdentifier the business entity identifier
     * @param businessType the business entity type
     * @param businessModule the business module
     * @param startDate filter by start date
     * @param endDate filter by end date
     * @return list of summaries grouped by user
     */
    @Override
    public ListDTO<TimeLogSummaryDTO> getSummaryByEntity(final String businessIdentifier,
            final String businessType, final String businessModule, final LocalDateTime startDate,
            final LocalDateTime endDate) {
        final TimeLogRequestDTO params = TimeLogRequestDTO.builder()
                .businessType(businessType)
                .businessIdentifier(businessIdentifier)
                .businessModule(businessModule)
                .startTime(startDate)
                .endTime(endDate)
                .build();

        final List<TimeLog> timeLogs = repository.findByFilters(params);

        final List<TimeLogSummaryDTO> list = timeLogs.stream()
                .map(mapper::toDTO)
                .collect(Collectors.groupingBy(TimeLogDTO::getUserId))
                .entrySet()
                .stream()
                .map(entry -> createSummary(entry.getValue(), entry.getKey(),
                        businessIdentifier, businessType, businessModule, startDate, endDate))
                .toList();
        return new ListDTO<>(list, Long.valueOf(list.size()));
    }

    /**
     * Check if a time log has valid time range.
     *
     * @param timeLog the time log to validate
     * @return true if the time log has valid start and end times
     */
    private boolean hasValidTimeRange(final TimeLogDTO timeLog) {
        return timeLog.getStartTime() != null
                && timeLog.getEndTime() != null
                && !timeLog.getEndTime().isBefore(timeLog.getStartTime());
    }

    /**
     * Calculate duration in minutes for a time log.
     *
     * @param timeLog the time log
     * @return duration in minutes
     */
    private long calculateDurationMinutes(final TimeLogDTO timeLog) {
        return Duration.between(timeLog.getStartTime(), timeLog.getEndTime()).toMinutes();
    }

    /**
     * Create a summary from a list of time logs.
     *
     * @param timeLogs the time logs to summarize
     * @param userId the user ID
     * @param businessIdentifier the business entity identifier
     * @param businessType the business entity type
     * @param businessModule the business module
     * @param startTime the start time
     * @param endTime the end time
     * @return the summary
     */
    private TimeLogSummaryDTO createSummary(final List<TimeLogDTO> timeLogs, final String userId,
            final String businessIdentifier, final String businessType, final String businessModule,
            final LocalDateTime startTime, final LocalDateTime endTime) {
        final long totalMinutes = timeLogs.stream()
                .filter(this::hasValidTimeRange)
                .mapToLong(this::calculateDurationMinutes)
                .sum();

        final TimeLogSummaryDTO summary = new TimeLogSummaryDTO();
        summary.setUserId(userId);
        summary.setBusinessType(businessType);
        summary.setBusinessIdentifier(businessIdentifier);
        summary.setBusinessModule(businessModule);
        summary.setStartTime(startTime);
        summary.setEndTime(endTime);
        summary.setTotalDurationMinutes(Long.valueOf(totalMinutes));
        summary.setTotalDurationHours(Double.valueOf((double) totalMinutes / 60.0));
        summary.setEntryCount(Long.valueOf(timeLogs.size()));

        return summary;
    }
}
