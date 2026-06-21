package com.cycrilabs.vuestra.accounting.core.institutions.control;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.CreateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionDTO;
import com.cycrilabs.vuestra.accounting.api.institutions.entity.UpdateInstitutionDTO;
import com.cycrilabs.vuestra.accounting.core.institutions.entity.Institution;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface InstitutionMapper {
    InstitutionDTO toDTO(final Institution entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
    })
    Institution fromDTO(final CreateInstitutionDTO dto);

    @BeanMapping(ignoreByDefault = true,
            nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(source = "name", target = "name"),
            @Mapping(source = "type", target = "type"),
            @Mapping(source = "color", target = "color"),
            @Mapping(source = "iconUrl", target = "iconUrl")
    })
    void patchDTO(final UpdateInstitutionDTO dto, @MappingTarget final Institution entity);

    default Institution institutionIdToInstitution(final UUID institutionId) {
        if (institutionId == null) {
            return null;
        }

        final Institution institution = new Institution();
        institution.setId(institutionId);
        return institution;
    }
}
