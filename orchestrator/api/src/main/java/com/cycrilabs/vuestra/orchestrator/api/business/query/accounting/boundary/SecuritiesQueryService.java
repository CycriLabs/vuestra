package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.time.LocalDate;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceSyncDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface SecuritiesQueryService {
    ListDTO<SecurityDTO> read(final String search);

    SecurityDTO read(final UUID id) throws DataNotFoundException;

    SecurityIconDTO readIcon(final UUID id) throws DataNotFoundException;

    ListDTO<SecurityPriceDTO> readPrices(final UUID id, final LocalDate startDate,
            final LocalDate endDate) throws DataNotFoundException;

    SecurityFundamentalsDTO readFundamentals(final UUID id) throws DataNotFoundException;

    SecurityPriceSyncDTO readPriceSync() throws DataNotFoundException;
}
