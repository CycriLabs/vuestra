package com.cycrilabs.vuestra.orchestrator.core.business.query.timelogs.boundary;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary.TimeLogsQueryService;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.boundary.TimeLogService;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsQueryServiceImpl implements TimeLogsQueryService {
    private final AuthenticatedUser authenticatedUser;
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
        if (userId == null) {
            return new ListDTO<>(List.of(), Long.valueOf(0));
        }
        queryParams.setUserId(userId);
        return service.getTimeLogs(queryParams);
    }

    /**
     * Get the ID new time logs of the current user are stored with: the person ID, or the
     * preferred username if there is no person (see the process creator variable).
     *
     * @return the user ID, or {@code null} without an authenticated user
     */
    private String getUserId() {
        return authenticatedUser.getPersonId() != null
               ? authenticatedUser.getPersonId()
               : authenticatedUser.getPreferredUsername();
    }
}
