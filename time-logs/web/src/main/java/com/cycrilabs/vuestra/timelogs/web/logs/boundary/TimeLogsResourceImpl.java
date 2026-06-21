package com.cycrilabs.vuestra.timelogs.web.logs.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.UpdateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.boundary.TimeLogsResource;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.entity.TimeLogRequestParamsDTO;

/**
 * REST resource implementation for time log operations.
 * Delegates business logic to the controller layer.
 */
@RequiredArgsConstructor
@RequestScoped
public class TimeLogsResourceImpl implements TimeLogsResource {
    private final TimeLogService timeLogController;
    private final SecurityContext securityContext;

    @Override
    public TimeLogDTO createTimeLog(final CreateTimeLogDTO request) {
        return timeLogController.createTimeLog(request);
    }

    @Override
    public TimeLogDTO getTimeLog(final UUID id) {
        return timeLogController.getTimeLog(id);
    }

    @Override
    public Response updateTimeLog(final UUID id, final UpdateTimeLogDTO request) {
        final TimeLogDTO timeLog = timeLogController.updateTimeLog(id, request);
        if (timeLog == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(timeLog).build();
    }

    @Override
    public Response deleteTimeLog(final UUID id) {
        final boolean deleted = timeLogController.deleteTimeLog(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    @Override
    public ListDTO<TimeLogDTO> getTimeLogs(final TimeLogRequestParamsDTO queryParams) {
        return timeLogController.getTimeLogs(
                TimeLogRequestDTO.builder()
                        .userId(queryParams.getUserId())
                        .businessIdentifier(queryParams.getBusinessIdentifier())
                        .businessType(queryParams.getBusinessType())
                        .businessModule(queryParams.getBusinessModule())
                        .startTime(queryParams.getStartTime())
                        .endTime(queryParams.getEndTime())
                        .top(queryParams.getTop())
                        .skip(queryParams.getSkip())
                        .sort(queryParams.getSort()
                                .stream()
                                .map(sort -> SortRequestDTO.builder()
                                        .field(sort.getField())
                                        .order(sort.getOrder())
                                        .build())
                                .collect(Collectors.toSet()))
                        .build()
        );
    }

    @Override
    public ListDTO<TimeLogDTO> getMyTimeLogs(final TimeLogRequestParamsDTO queryParams) {
        final String userId = getUserId();
        queryParams.setUserId(userId);
        return timeLogController.getTimeLogs(
                TimeLogRequestDTO.builder()
                        .userId(queryParams.getUserId())
                        .businessIdentifier(queryParams.getBusinessIdentifier())
                        .businessType(queryParams.getBusinessType())
                        .businessModule(queryParams.getBusinessModule())
                        .startTime(queryParams.getStartTime())
                        .endTime(queryParams.getEndTime())
                        .top(queryParams.getTop())
                        .skip(queryParams.getSkip())
                        .sort(queryParams.getSort()
                                .stream()
                                .map(sort -> SortRequestDTO.builder()
                                        .field(sort.getField())
                                        .order(sort.getOrder())
                                        .build())
                                .collect(Collectors.toSet()))
                        .build()

        );
    }

    /**
     * Get the current user ID from the security context.
     *
     * @return the user ID
     */
    private String getUserId() {
        if (securityContext != null && securityContext.getUserPrincipal() != null) {
            return securityContext.getUserPrincipal().getName();
        }
        // Default for non-authenticated contexts (e.g., testing)
        return "system";
    }
}
