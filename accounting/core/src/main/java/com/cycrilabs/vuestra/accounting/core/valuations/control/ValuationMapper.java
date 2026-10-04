package com.cycrilabs.vuestra.accounting.core.valuations.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface ValuationMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "account", "time", "issueDate", "excluded",
            "status", "externalId", "importId", "lockedAttributes" })
    ValuationDTO toDTO(final Valuation entity);
}
