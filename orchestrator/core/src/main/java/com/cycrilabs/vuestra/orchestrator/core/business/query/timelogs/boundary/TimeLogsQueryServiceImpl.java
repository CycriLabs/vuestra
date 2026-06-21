package com.cycrilabs.vuestra.orchestrator.core.business.query.timelogs.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.SecurityContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary.TimeLogsQueryService;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsQueryServiceImpl implements TimeLogsQueryService {
    private final SecurityContext securityContext;
    private final TimeLogService service;

    @Override
    public TimeLogDTO getTimeLog(final UUID id) {
        return service.getTimeLog(id);
    }

    @Override
    public ListDTO<TimeLogDTO> getTimeLogs(final TimeLogRequestDTO queryParams) {
        return service.getTimeLogs(queryParams);
    }

    @Override
    public ListDTO<TimeLogDTO> getMyTimeLogs(final TimeLogRequestDTO queryParams) {
        final String userId = getUserId();
        queryParams.setUserId(userId);
        return service.getTimeLogs(queryParams);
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
