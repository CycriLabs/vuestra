package com.cycrilabs.vuestra.orchestrator.web.business.command.agentsessions.boundary;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Answers the exceptions of agent sessions.
 */
public final class AgentSessionErrors {
    private AgentSessionErrors() {
    }

    /**
     * Status 400 with one detail per problem.
     */
    public static WebApplicationException badRequest(final InvalidAgentSessionException e) {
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
