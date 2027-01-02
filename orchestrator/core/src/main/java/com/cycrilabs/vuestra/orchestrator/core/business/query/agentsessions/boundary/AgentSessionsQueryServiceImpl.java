package com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.boundary;

import java.io.OutputStream;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.access.boundary.AgentSessionAccessService;
import com.cycrilabs.vuestra.agentsessions.api.files.boundary.AgentSessionFilesService;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.boundary.AgentSessionsService;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary.AgentSessionsQueryService;
import com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control.AgentSessionAccess;
import com.cycrilabs.vuestra.orchestrator.core.business.query.agentsessions.control.SharedSessionReferences;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.access.Principals;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsQueryServiceImpl implements AgentSessionsQueryService {
    private final AgentSessionAccess access;
    private final AgentSessionAccessService accessService;
    private final AgentSessionFilesService filesService;
    private final Principals principals;
    private final SharedSessionReferences references;
    private final AgentSessionsService service;

    @Override
    public ListDTO<AgentSessionDTO> read(final AgentSessionsRequestDTO requestParams) {
        checkLinkedIssue(requestParams);
        final ListDTO<AgentSessionDTO> sessions = service.read(requestParams, access.context());
        references.hideUnreadable(sessions.getData());
        return sessions;
    }

    @Override
    public AgentSessionStatisticsDTO readStatistics(
            final AgentSessionStatisticsRequestDTO request) {
        checkLinkedIssue(request);
        return service.readStatistics(request, access.context());
    }

    private void checkLinkedIssue(final AgentSessionsRequestDTO request) {
        request.setLinkedIssueReadable(
                request.linkedIssueId().filter(references::isReadable).isPresent());
    }

    @Override
    public AgentSessionDTO read(final UUID id) throws DataNotFoundException {
        final AgentSessionDTO session = service.read(id, access.context());
        references.hideUnreadable(List.of(session));
        return session;
    }

    @Override
    public ListDTO<AgentSessionFileDTO> readFiles(final UUID id) throws DataNotFoundException {
        return filesService.readAll(id, access.context());
    }

    @Override
    public AgentSessionFileDTO readFile(final UUID id, final UUID fileId)
            throws DataNotFoundException {
        return filesService.read(id, fileId, access.context());
    }

    @Override
    public void writeFileContent(final UUID id, final UUID fileId,
            final OutputStream outputStream) throws DataNotFoundException {
        filesService.writeContent(id, fileId, access.context(), outputStream);
    }

    @Override
    public AccessDTO readAccess(final UUID id) throws DataNotFoundException {
        return principals.resolve(accessService.readAccess(id, access.context()));
    }
}
