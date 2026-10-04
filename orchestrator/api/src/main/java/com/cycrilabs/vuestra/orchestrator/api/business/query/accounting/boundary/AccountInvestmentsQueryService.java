package com.cycrilabs.vuestra.orchestrator.api.business.query.accounting.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface AccountInvestmentsQueryService {
    ListDTO<TradeDTO> readTrades(final UUID accountId) throws DataNotFoundException;

    PortfolioDTO portfolio(final UUID accountId) throws DataNotFoundException;
}
