package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AgentSessionsQueryResource {
    /**
     * List the sessions the current user may read; see {@link AgentSessionsRequestParamDTO} for the
     * filters and sort fields. An invalid link or sort field is answered with 400.
     */
    @GET
    ListDTO<AgentSessionDTO> read(
            @BeanParam @Valid final AgentSessionsRequestParamDTO requestParams);

    @GET
    @Path("{id}")
    AgentSessionDTO read(@PathParam("id") final UUID id);
}
