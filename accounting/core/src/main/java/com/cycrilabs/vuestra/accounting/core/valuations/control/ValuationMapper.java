package com.cycrilabs.vuestra.accounting.core.valuations.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.UpdateValuationDTO;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationDTO;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface ValuationMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "account", "time", "issueDate", "excluded",
            "status", "externalId", "importId", "lockedAttributes" })
    ValuationDTO toDTO(final Valuation entity);

    /**
     * Applies the change; fields left {@code null} in the request are kept.
     */
    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "date", source = "date")
    @Mapping(target = "amount", source = "amount")
    @Mapping(target = "name", source = "name")
    @Mapping(target = "notes", source = "notes")
    void patchDTO(UpdateValuationDTO dto, @MappingTarget Valuation entity);
}
