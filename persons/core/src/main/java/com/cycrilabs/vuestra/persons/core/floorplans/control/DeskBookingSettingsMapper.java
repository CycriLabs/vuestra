package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.UpdateDeskBookingSettingsDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DeskBookingSettingsMapper {
    /**
     * The organization is passed separately: the defaults of an organization without stored
     * settings have no organization set.
     */
    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "creator", "created", "updated",
            "organization" })
    DeskBookingSettingsDTO toDTO(DeskBookingSettings entity, UUID organizationId);

    /**
     * Applies the change; settings left {@code null} in the request are kept.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "creator", ignore = true)
    @Mapping(target = "created", ignore = true)
    @Mapping(target = "updated", ignore = true)
    @Mapping(target = "organization", ignore = true)
    void update(UpdateDeskBookingSettingsDTO dto, @MappingTarget DeskBookingSettings entity);
}
