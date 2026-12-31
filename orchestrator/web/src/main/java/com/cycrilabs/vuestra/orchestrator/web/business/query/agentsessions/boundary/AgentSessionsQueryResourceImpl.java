package com.cycrilabs.vuestra.orchestrator.web.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.orchestrator.api.business.query.agentsessions.boundary.AgentSessionsQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.boundary.AgentSessionsQueryResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamMapper;
import com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary.AccessErrors;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

@RequiredArgsConstructor
@RequestScoped
public class AgentSessionsQueryResourceImpl implements AgentSessionsQueryResource {
    private final AgentSessionsQueryService service;

    @Override
    public ListDTO<AgentSessionDTO> read(final AgentSessionsRequestParamDTO requestParams) {
        try {
            return service.read(AgentSessionsRequestParamMapper.toRequest(requestParams));
        } catch (final InvalidAgentSessionException e) {
            throw badRequest(e);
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
    public AccessDTO readAccess(final UUID id) {
        return AccessErrors.answer(() -> service.readAccess(id));
    }

    private static WebApplicationException badRequest(final InvalidAgentSessionException e) {
        return new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                .entity(APIErrorDTO.builder()
                        .status(Response.Status.BAD_REQUEST)
                        .errorCode(InvalidAgentSessionException.ERROR_CODE)
                        .message(e.getMessage())
                        .details(e.getDetails())
                        .build())
                .type(MediaType.APPLICATION_JSON)
                .build());
    }
}
