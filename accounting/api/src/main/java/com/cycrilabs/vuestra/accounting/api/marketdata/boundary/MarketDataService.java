package com.cycrilabs.vuestra.accounting.api.marketdata.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.MarketDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Market data of an external provider, e.g. Yahoo Finance. The provider is configured with
 * {@code accounting.market-data.provider}.
 *
 * @throws MarketDataUnavailableException
 *         if the provider is disabled or cannot be reached
 */
public interface MarketDataService {
    /**
     * Lists the instruments of the provider matching the search text, e.g. to pre-fill a new
     * security; empty if the search text is blank.
     */
    ListDTO<InstrumentDTO> searchInstruments(String search);

    /**
     * Reads an instrument by its provider symbol, including the details the search does not
     * return (e.g. the currency).
     */
    InstrumentDTO readInstrument(String symbol) throws DataNotFoundException;

    /**
     * Reads the current key figures of the security, e.g. its P/E ratio. The latest key figures
     * are stored per security and served while they are younger than
     * {@code vuestra.accounting.market-data.fundamentals-max-age}, or if the provider is
     * unavailable.
     *
     * @throws DataNotFoundException
     *         if the security does not exist or the provider has no data for it
     */
    SecurityFundamentalsDTO readFundamentals(UUID securityId) throws DataNotFoundException;
}
