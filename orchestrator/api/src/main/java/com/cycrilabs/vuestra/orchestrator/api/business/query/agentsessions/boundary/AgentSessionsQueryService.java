package com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AgentSessionsQueryService {
    ListDTO<AgentSessionDTO> read(@Valid final AgentSessionsRequestDTO requestParams);

    AgentSessionDTO read(final UUID id) throws DataNotFoundException;
}
