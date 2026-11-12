package com.cycrilabs.vuestra.accounting.core.earnings.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.integrations.earnings.api.entity.EarningsEvent;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface EarningsEventMapper {
    /**
     * Maps an event of a provider without its security; the caller knows it.
     */
    @Mapping(target = "securityId", ignore = true)
    EarningsEventDTO toDTO(final EarningsEvent event);
}
