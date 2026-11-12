package com.cycrilabs.vuestra.accounting.core.dividends.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.integrations.dividends.api.entity.DividendEvent;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DividendEventMapper {
    /**
     * Maps an event of a provider without its security; the caller knows it.
     */
    @Mapping(target = "securityId", ignore = true)
    DividendEventDTO toDTO(final DividendEvent event);
}
