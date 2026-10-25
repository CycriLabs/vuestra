package com.cycrilabs.vuestra.accounting.api.investments.boundary;

import java.time.LocalDate;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.investments.entity.CreateSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityIconDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetProviderSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.SetSecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.api.investments.entity.UpdateSecurityDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface SecuritiesService {
    SecurityDTO create(CreateSecurityDTO payload);

    void update(UUID id, UpdateSecurityDTO payload) throws DataNotFoundException;

    /**
     * Deletes the security together with its prices and its watchlist entry. A security with
     * trades cannot be deleted.
     */
    void delete(UUID id) throws DataNotFoundException;

    /**
     * Lists the securities whose ticker, name or ISIN contains the search text; all if empty.
     */
    ListDTO<SecurityDTO> read(String search);

    SecurityDTO read(UUID id) throws DataNotFoundException;

    /**
     * Reads the stored icon of the security; if none was looked up yet, it is read from the
     * configured icon provider and stored first.
     *
     * @throws DataNotFoundException if the security does not exist or has no icon
     */
    SecurityIconDTO readIcon(UUID id) throws DataNotFoundException;

    /**
     * Sets the price of the security on a day and recalculates the investment accounts holding
     * it.
     */
    SecurityPriceDTO setPrice(UUID securityId, SetSecurityPriceDTO payload)
            throws DataNotFoundException;

    /**
     * Sets a price retrieved from a market-data provider. A manual price of the day is kept, a
     * provider price of the day is replaced only by a newer one; the investment accounts holding
     * the security are recalculated if the price is stored.
     *
     * @param payload a valid price
     * @return the price of the security on the day after applying the given one, i.e. the given
     * one or the kept existing one
     */
    SecurityPriceDTO setProviderPrice(UUID securityId, SetProviderSecurityPriceDTO payload)
            throws DataNotFoundException;

    ListDTO<SecurityPriceDTO> readPrices(UUID securityId, LocalDate startDate, LocalDate endDate)
            throws DataNotFoundException;
}
