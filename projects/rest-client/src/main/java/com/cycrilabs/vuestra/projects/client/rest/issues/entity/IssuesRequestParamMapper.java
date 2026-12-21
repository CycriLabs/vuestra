package com.cycrilabs.vuestra.projects.client.rest.issues.entity;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;

/**
 * Maps the query parameters of an issue list request ({@link IssuesRequestParamDTO}) to the
 * service level request DTO ({@link IssuesRequestDTO}).
 */
public final class IssuesRequestParamMapper {
    private IssuesRequestParamMapper() {
    }

    /**
     * Maps the paging, sorting and filter parameters to a new {@link IssuesRequestDTO}.
     *
     * @param requestParams the query parameters of the issue list request
     * @return the mapped issues request
     */
    public static IssuesRequestDTO toIssuesRequest(final IssuesRequestParamDTO requestParams) {
        if (requestParams == null) {
            return IssuesRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(IssuesRequestDTO.builder(), requestParams)
                .parents(requestParams.getParents())
                .projects(requestParams.getProjects())
                .workflowStates(requestParams.getWorkflowStates())
                .assignees(requestParams.getAssignees())
                .types(requestParams.getTypes())
                .priorities(requestParams.getPriorities())
                .sprints(requestParams.getSprints())
                .backlog(requestParams.getBacklog())
                .categories(requestParams.getCategories())
                .search(requestParams.getSearch())
                .build();
    }
}
