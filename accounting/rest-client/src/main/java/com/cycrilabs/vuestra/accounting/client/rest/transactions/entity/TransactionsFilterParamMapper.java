package com.cycrilabs.vuestra.accounting.client.rest.transactions.entity;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of a transaction list request ({@link TransactionsFilterParamDTO})
 * to the service level filter ({@link TransactionsFilterDTO}).
 */
public final class TransactionsFilterParamMapper {
    private TransactionsFilterParamMapper() {
    }

    /**
     * Maps the paging, sorting and filter parameters to a new {@link TransactionsFilterDTO}.
     *
     * @param requestParams the query parameters of the transaction list request
     * @return the mapped filter
     */
    public static TransactionsFilterDTO toFilter(final TransactionsFilterParamDTO requestParams) {
        if (requestParams == null) {
            return TransactionsFilterDTO.builder().build();
        }
        return ListRequestParamMapper.apply(TransactionsFilterDTO.builder(), requestParams)
                .description(requestParams.getDescription())
                .startDate(requestParams.getStartDate())
                .endDate(requestParams.getEndDate())
                .status(requestParams.getStatus())
                .category(requestParams.getCategory())
                .build();
    }
}
