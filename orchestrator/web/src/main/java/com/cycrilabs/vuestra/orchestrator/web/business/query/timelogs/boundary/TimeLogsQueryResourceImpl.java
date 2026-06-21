package com.cycrilabs.vuestra.orchestrator.web.business.query.timelogs.boundary;

import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.timelogs.boundary.TimeLogsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.timelogs.boundary.TimeLogsQueryResource;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;
import com.cycrilabs.vuestra.timelogs.client.rest.logs.entity.TimeLogRequestParamsDTO;

@RequiredArgsConstructor
@RequestScoped
public class TimeLogsQueryResourceImpl implements TimeLogsQueryResource {
    private final TimeLogsQueryService service;

    @Override
    public TimeLogDTO getTimeLog(final UUID id) {
        return service.getTimeLog(id);
    }

    @Override
    public ListDTO<TimeLogDTO> getTimeLogs(final TimeLogRequestParamsDTO queryParams) {
        return service.getTimeLogs(TimeLogRequestDTO.builder()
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
                .build());
    }

    @Override
    public ListDTO<TimeLogDTO> getMyTimeLogs(final TimeLogRequestParamsDTO queryParams) {
        return getTimeLogs(queryParams);
    }
}
