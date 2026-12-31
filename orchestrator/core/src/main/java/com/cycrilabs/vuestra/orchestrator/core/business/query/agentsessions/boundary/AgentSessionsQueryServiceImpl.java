package com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.agentsessions.api.sessions.boundary.AgentSessionsService;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary.AgentSessionsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control.AgentSessionAccess;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsQueryServiceImpl implements AgentSessionsQueryService {
    private final AgentSessionAccess access;
    private final AgentSessionsService service;

    @Override
    public ListDTO<AgentSessionDTO> read(final AgentSessionsRequestDTO requestParams) {
        return service.read(requestParams, access.context());
    }

    @Override
    public AgentSessionDTO read(final UUID id) throws DataNotFoundException {
        return service.read(id, access.context());
    }
}
