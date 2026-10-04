package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface ExchangeRateMapper {
    ExchangeRateDTO toDTO(final ExchangeRate entity);
}
