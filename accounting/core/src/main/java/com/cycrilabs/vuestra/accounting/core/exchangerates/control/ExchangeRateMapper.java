package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface ExchangeRateMapper {
    ExchangeRateDTO toDTO(final ExchangeRate entity);

    /**
     * Maps the rate without its source; the caller decides it.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    @Mapping(target = "source", ignore = true)
    ExchangeRate fromDTO(final SetExchangeRateDTO payload);

    SetExchangeRateDTO toDTO(
            final com.cycrilabs.vuestra.integrations.exchangerates.api.entity.ExchangeRate rate);
}
