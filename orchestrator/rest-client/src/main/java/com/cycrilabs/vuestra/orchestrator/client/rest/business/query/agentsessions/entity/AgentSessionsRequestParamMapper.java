package com.cycrilabs.vuestra.orchestrator.client.rest.business.query.agentsessions.entity;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of the agent sessions ({@link AgentSessionsRequestParamDTO}) to the
 * service level request DTO ({@link AgentSessionsRequestDTO}).
 */
public final class AgentSessionsRequestParamMapper {
    private AgentSessionsRequestParamMapper() {
    }

    public static AgentSessionsRequestDTO toRequest(
            final AgentSessionsRequestParamDTO requestParams) {
        return ListRequestParamMapper.apply(AgentSessionsRequestDTO.builder(), requestParams)
                .search(requestParams.getSearch())
                .repository(requestParams.getRepository())
                .branch(requestParams.getBranch())
                .agentRoles(requestParams.getAgentRoles())
                .statuses(requestParams.getStatuses())
                .startedFrom(requestParams.getStartedFrom())
                .startedTo(requestParams.getStartedTo())
                .link(requestParams.getLink())
                .parentId(requestParams.getParentId())
                .permission(requestParams.getPermission())
                .build();
    }
}
