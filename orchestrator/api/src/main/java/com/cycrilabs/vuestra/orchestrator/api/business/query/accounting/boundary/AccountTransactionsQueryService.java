package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionsFilterDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountTransactionsQueryService {
    ListDTO<TransactionDTO> read(final UUID accountId,
            @Valid final TransactionsFilterDTO filterParams);

    ListDTO<DataPointDTO> readData(final UUID accountId, @Valid final DataFilterDTO filterParams)
            throws DataNotFoundException;
}
