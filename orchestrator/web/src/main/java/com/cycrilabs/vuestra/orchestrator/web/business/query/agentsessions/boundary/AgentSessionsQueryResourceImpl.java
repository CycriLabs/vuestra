package com.cycrilabs.vuestra.orchestrator.web.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.StreamingOutput;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary.AgentSessionsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.boundary.AgentSessionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionStatisticsRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;
import com.cycrilabs.vuestra.orchestrator.web.business.command.agentsessions.boundary.AgentSessionErrors;
import com.cycrilabs.vuestra.orchestrator.web.infrastructure.ContentDispositions;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsQueryResourceImpl implements AgentSessionsQueryResource {
    private final AgentSessionsQueryService service;

    @Override
    public ListDTO<AgentSessionDTO> read(final AgentSessionsRequestParamDTO requestParams) {
        try {
            return service.read(AgentSessionsRequestParamMapper.toRequest(requestParams));
        } catch (final InvalidAgentSessionException e) {
            throw AgentSessionErrors.badRequest(e);
        }
    }

    @Override
    public AgentSessionStatisticsDTO readStatistics(
            final AgentSessionStatisticsRequestParamDTO requestParams) {
        try {
            return service.readStatistics(
                    AgentSessionsRequestParamMapper.toRequest(requestParams));
        } catch (final InvalidAgentSessionException e) {
            throw AgentSessionErrors.badRequest(e);
        }
    }

    @Override
    public AgentSessionDTO read(final UUID id) {
        try {
            return service.read(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public ListDTO<AgentSessionFileDTO> readFiles(final UUID id) {
        try {
            return service.readFiles(id);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
    }

    @Override
    public Response downloadFile(final UUID id, final UUID fileId) {
        final AgentSessionFileDTO file;
        try {
            file = service.readFile(id, fileId);
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        }
        final StreamingOutput content = outputStream -> {
            try {
                service.writeFileContent(id, fileId, outputStream);
            } catch (final DataNotFoundException e) {
                throw new NotFoundException(e.getMessage());
            }
        };
        return Response.ok(content, file.getMimeType())
                .header(HttpHeaders.CONTENT_LENGTH, Long.valueOf(file.getSize()))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDispositions.attachment(
                        file.getName().substring(file.getName().lastIndexOf('/') + 1)))
                .build();
    }

    @Override
    public AccessDTO readAccess(final UUID id) {
        return AccessErrors.answer(() -> service.readAccess(id));
    }
}
