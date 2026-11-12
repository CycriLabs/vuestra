package com.cycrilabs.vuestra.timelogs.client.rest.logs.entity;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogRequestDTO;

/**
 * Maps the query parameters of a time log list request ({@link TimeLogRequestParamsDTO}) to the
 * service level request ({@link TimeLogRequestDTO}).
 */
public final class TimeLogRequestParamMapper {
    private TimeLogRequestParamMapper() {
    }

    /**
     * Maps paging, sorting and all filters to a new {@link TimeLogRequestDTO}.
     *
     * @param requestParams the query parameters of the time log list request
     * @return the mapped request
     */
    public static TimeLogRequestDTO toRequest(final TimeLogRequestParamsDTO requestParams) {
        if (requestParams == null) {
            return TimeLogRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(TimeLogRequestDTO.builder(), requestParams)
                .userId(requestParams.getUserId())
                .businessIdentifier(requestParams.getBusinessIdentifier())
                .businessType(requestParams.getBusinessType())
                .businessModule(requestParams.getBusinessModule())
                .startTime(requestParams.getStartTime())
                .endTime(requestParams.getEndTime())
                .build();
    }
}
