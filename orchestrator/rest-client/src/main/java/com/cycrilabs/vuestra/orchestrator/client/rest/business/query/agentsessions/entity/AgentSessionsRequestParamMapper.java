package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of the agent sessions ({@link AgentSessionsRequestParamDTO}) and of
 * their statistics ({@link AgentSessionStatisticsRequestParamDTO}) to the service level request
 * DTOs.
 */
public final class AgentSessionsRequestParamMapper {
    private AgentSessionsRequestParamMapper() {
    }

    public static AgentSessionsRequestDTO toRequest(
            final AgentSessionsRequestParamDTO requestParams) {
        return apply(AgentSessionsRequestDTO.builder(), requestParams).build();
    }

    public static AgentSessionStatisticsRequestDTO toRequest(
            final AgentSessionStatisticsRequestParamDTO requestParams) {
        return apply(AgentSessionStatisticsRequestDTO.builder(), requestParams)
                .interval(requestParams.getInterval())
                .timeZone(requestParams.getTimeZone())
                .build();
    }

    private static <B extends AgentSessionsRequestDTO.AgentSessionsRequestDTOBuilder<?, ?>> B apply(
            final B builder, final AgentSessionsRequestParamDTO requestParams) {
        ListRequestParamMapper.apply(builder, requestParams)
                .search(requestParams.getSearch())
                .repository(requestParams.getRepository())
                .branch(requestParams.getBranch())
                .agentRoles(requestParams.getAgentRoles())
                .statuses(requestParams.getStatuses())
                .startedFrom(requestParams.getStartedFrom())
                .startedTo(requestParams.getStartedTo())
                .link(requestParams.getLink())
                .parentId(requestParams.getParentId())
                .permission(requestParams.getPermission());
        return builder;
    }
}
