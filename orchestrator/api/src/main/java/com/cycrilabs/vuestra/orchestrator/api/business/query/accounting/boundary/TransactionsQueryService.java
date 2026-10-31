package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

public interface TransactionsQueryService {
    ListDTO<TransactionDTO> read(@Valid final TransactionsFilterDTO filterParams);

    TransactionTotalsDTO totals(@Valid final TransactionsFilterDTO filterParams);
}
