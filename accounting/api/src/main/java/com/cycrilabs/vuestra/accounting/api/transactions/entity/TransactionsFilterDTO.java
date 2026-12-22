package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.time.LocalDate;
import java.util.Set;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
public class TransactionsFilterDTO extends PageRequestDTO {
    /**
     * Default category for transactions that do not have a specific category assigned. Add this
     * category to the {@link TransactionsFilterDTO#category} to include uncategorized
     * transactions in the results.
     */
    public static final String UNCATEGORIZED = "uncategorized";

    private String description;
    /**
     * First day of the period.
     */
    private LocalDate startDate;
    /**
     * Last day of the period, included.
     */
    private LocalDate endDate;
    private Set<TransactionStatus> status;
    private Set<String> category;
}
