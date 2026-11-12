package com.cycrilabs.vuestra.accounting.core.marketdata.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ValueMapping;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.InstrumentDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.QuoteDTO;
import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Instrument;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.Quote;
import com.cycrilabs.vuestra.integrations.marketdata.api.entity.SecurityFundamentals;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentType;

/**
 * Maps the data of a market data provider to the DTOs of the accounting.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface MarketDataMapper {
    @Mapping(target = "assetClass", source = "type")
    @Mapping(target = "assetSubClass", source = "type")
    InstrumentDTO toDTO(final Instrument instrument);

    QuoteDTO toDTO(final Quote quote);

    /**
     * Maps the key figures without their security; the caller knows it.
     */
    @Mapping(target = "securityId", ignore = true)
    SecurityFundamentalsDTO toDTO(final SecurityFundamentals fundamentals);

    /**
     * Only stocks have a known asset class: providers do not tell whether e.g. an ETF holds
     * stocks or bonds, so funds are only classified by their sub class.
     */
    @ValueMapping(source = "STOCK", target = "EQUITY")
    @ValueMapping(source = MappingConstants.ANY_REMAINING, target = MappingConstants.NULL)
    AssetClass toAssetClass(final InstrumentType type);

    AssetSubClass toAssetSubClass(final InstrumentType type);
}
