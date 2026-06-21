package com.cycrilabs.vuestra.business.identifiers.core.definitions.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.BusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.api.definitions.entity.CreateBusinessIdentifierDefinitionDTO;
import com.cycrilabs.vuestra.business.identifiers.core.definitions.entity.BusinessIdentifierDefinition;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface BusinessIdentifierDefinitionsMapper {
    @Mappings(value = {
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true)
    })
    BusinessIdentifierDefinition fromDTO(final CreateBusinessIdentifierDefinitionDTO dto);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "deleted" })
    BusinessIdentifierDefinitionDTO toDTO(final BusinessIdentifierDefinition entity);
}
