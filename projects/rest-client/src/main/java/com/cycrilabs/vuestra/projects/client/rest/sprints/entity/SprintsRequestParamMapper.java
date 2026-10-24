package com.cycrilabs.vuestra.projects.client.rest.sprints.entity;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;

/**
 * Maps the query parameters of a sprint list request ({@link SprintsRequestParamDTO}) to the
 * service level request DTO ({@link SprintsRequestDTO}).
 */
public final class SprintsRequestParamMapper {
    private SprintsRequestParamMapper() {
    }

    /**
     * Maps the paging, sorting and filter parameters to a new {@link SprintsRequestDTO}.
     *
     * @param requestParams the query parameters of the sprint list request
     * @return the mapped sprints request
     */
    public static SprintsRequestDTO toSprintsRequest(final SprintsRequestParamDTO requestParams) {
        if (requestParams == null) {
            return SprintsRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(SprintsRequestDTO.builder(), requestParams)
                .states(requestParams.getStates())
                .build();
    }
}
