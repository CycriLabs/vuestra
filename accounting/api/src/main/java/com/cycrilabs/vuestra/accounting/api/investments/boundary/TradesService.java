package com.cycrilabs.vuestra.accounting.api.investments.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateTradeDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.PortfolioDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TradesService {
    TradeDTO create(UUID accountId, CreateTradeDTO payload) throws DataNotFoundException;

    ListDTO<TradeDTO> read(UUID accountId) throws DataNotFoundException;

    TradeDTO readOne(UUID id) throws DataNotFoundException;

    void delete(UUID id) throws DataNotFoundException;

    /**
     * Returns the current holdings of the account with market value, cost basis and gains.
     */
    PortfolioDTO portfolio(UUID accountId) throws DataNotFoundException;
}
