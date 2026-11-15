package com.cycrilabs.vuestra.batch.processing.client.rest.executions.entity;

import com.cycrilabs.vuestra.batch.processing.api.executions.entity.BatchExecutionsFilterDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of the execution history ({@link BatchExecutionsFilterParamDTO}) to
 * the service level filter ({@link BatchExecutionsFilterDTO}).
 */
public final class BatchExecutionsFilterParamMapper {
    private BatchExecutionsFilterParamMapper() {
    }

    public static BatchExecutionsFilterDTO toFilter(
            final BatchExecutionsFilterParamDTO requestParams) {
        if (requestParams == null) {
            return BatchExecutionsFilterDTO.builder().build();
        }
        return ListRequestParamMapper.apply(BatchExecutionsFilterDTO.builder(), requestParams)
                .jobName(requestParams.getJobName())
                .status(requestParams.getStatus())
                .source(requestParams.getSource())
                .scheduleId(requestParams.getScheduleId())
                .createdFrom(requestParams.getCreatedFrom())
                .createdTo(requestParams.getCreatedTo())
                .build();
    }
}
