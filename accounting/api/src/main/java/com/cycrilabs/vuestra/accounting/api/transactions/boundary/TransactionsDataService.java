package com.cycrilabs.vuestra.accounting.api.transactions.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.DataFilterDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.DataPointDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TransactionsDataService {
    ListDTO<DataPointDTO> readData(UUID accountId, DataFilterDTO dateFilter) throws
            DataNotFoundException;
}
