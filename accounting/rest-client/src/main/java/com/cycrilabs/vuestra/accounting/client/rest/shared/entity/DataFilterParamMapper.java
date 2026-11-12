package com.cycrilabs.vuestra.accounting.client.rest.shared.entity;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;

/**
 * Maps the query parameters of a data point request ({@link DataFilterParamDTO}) to the service
 * level filter ({@link DataFilterDTO}).
 */
public final class DataFilterParamMapper {
    private DataFilterParamMapper() {
    }

    /**
     * Maps the time range and the desired number of data points to a new {@link DataFilterDTO}.
     *
     * @param requestParams the query parameters of the data point request
     * @return the mapped filter
     */
    public static DataFilterDTO toFilter(final DataFilterParamDTO requestParams) {
        if (requestParams == null) {
            return DataFilterDTO.builder().build();
        }
        return DataFilterDTO.builder()
                .startDate(requestParams.getStartDate())
                .endDate(requestParams.getEndDate())
                .desiredDataPoints(requestParams.getDesiredDataPoints())
                .build();
    }
}
