package com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary;

import java.io.OutputStream;
import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsRequestDTO;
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
     * Totals of the sessions that {@link #read(AgentSessionsRequestDTO)} finds with the same
     * filters.
     */
    AgentSessionStatisticsDTO readStatistics(
            @Valid final AgentSessionStatisticsRequestDTO request);

    /**
     * A session, with the same references left out as in the list, and with the ID of its parent if
     * the user may read that.
     */
    AgentSessionDTO read(final UUID id) throws DataNotFoundException;

    /**
     * The files of a session, ordered by name; requires {@code READ}.
     */
    ListDTO<AgentSessionFileDTO> readFiles(final UUID id) throws DataNotFoundException;

    /**
     * A file of a session; requires {@code READ}.
     */
    AgentSessionFileDTO readFile(final UUID id, final UUID fileId) throws DataNotFoundException;

    /**
     * Write the content of a file of a session to the stream; requires {@code READ}.
     */
    void writeFileContent(final UUID id, final UUID fileId, final OutputStream outputStream)
            throws DataNotFoundException;

    /**
     * Owner, visibility and entries of a session, with names; requires {@code MANAGE}.
     */
    AccessDTO readAccess(final UUID id) throws DataNotFoundException;
}
