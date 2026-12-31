package com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AgentSessionsQueryService {
    /**
     * The sessions the current user may read. The project and the Vuestra issues of a session are
     * left out unless the user may read them or manage the session.
     */
    ListDTO<AgentSessionDTO> read(@Valid final AgentSessionsRequestDTO requestParams);

    /**
     * A session, with the same references left out as in the list.
     */
    AgentSessionDTO read(final UUID id) throws DataNotFoundException;

    /**
     * Owner, visibility and entries of a session, with names; requires {@code MANAGE}.
     */
    AccessDTO readAccess(final UUID id) throws DataNotFoundException;
}
