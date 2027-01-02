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
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.acl.ext.dto.AccessDTO;
import com.cycrilabs.vuestra.agentsessions.api.files.entity.AgentSessionFileDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionStatisticsRequestParamDTO;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity.AgentSessionsRequestParamDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface AgentSessionsQueryResource {
    /**
     * List the sessions the current user may read; see {@link AgentSessionsRequestParamDTO} for the
     * filters and sort fields. An invalid link or sort field is answered with 400. The project and
     * the Vuestra issues of a session are left out unless the user may read them or manage the
     * session.
     */
    @GET
    ListDTO<AgentSessionDTO> read(
            @BeanParam @Valid final AgentSessionsRequestParamDTO requestParams);

    /**
     * Totals of the sessions that the list returns with the same filters; see
     * {@link AgentSessionStatisticsRequestParamDTO} for the parameters. 400 if the period is
     * missing, empty or longer than 366 days, or if the interval, the time zone or the link is
     * invalid.
     */
    @GET
    @Path("statistics")
    AgentSessionStatisticsDTO readStatistics(
            @BeanParam @Valid final AgentSessionStatisticsRequestParamDTO requestParams);

    /**
     * Read a session, with the same references left out as in the list. Unlike the list, it has the
     * {@code parentId}, if the parent is stored and the current user may read it.
     */
    @GET
    @Path("{id}")
    AgentSessionDTO read(@PathParam("id") final UUID id);

    /**
     * List the files of a session, ordered by name.
     */
    @GET
    @Path("{id}/files")
    ListDTO<AgentSessionFileDTO> readFiles(@PathParam("id") final UUID id);

    /**
     * Download a file of a session, byte by byte as it was uploaded. A compressed file stays
     * compressed.
     */
    @GET
    @Path("{id}/files/{fileId}")
    @Produces(MediaType.APPLICATION_OCTET_STREAM)
    Response downloadFile(@PathParam("id") final UUID id,
            @PathParam("fileId") final UUID fileId);

    /**
     * Owner, visibility and entries of a session; 403 without the permission {@code MANAGE}.
     */
    @GET
    @Path("{id}/access")
    AccessDTO readAccess(@PathParam("id") final UUID id);
}
