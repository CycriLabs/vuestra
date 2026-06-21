package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.time.LocalDateTime;
import java.util.Set;

import jakarta.ws.rs.QueryParam;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class TransactionsFilterParamDTO extends ListRequestParamDTO {
    /**
     * Default category for transactions that do not have a specific category assigned. Add this
     * category to the {@link TransactionsFilterParamDTO#category} to include uncategorized
     * transactions in the results.
     */
    public static final String UNCATEGORIZED = "uncategorized";

    @QueryParam("description")
    private String description;
    @QueryParam("startDate")
    private LocalDateTime startDate;
    @QueryParam("endDate")
    private LocalDateTime endDate;
    @QueryParam("status")
    private Set<TransactionStatus> status;
    @QueryParam("category")
    private Set<String> category;
}
