package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateDeskDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        unmappedSourcePolicy = org.mapstruct.ReportingPolicy.IGNORE)
public interface DeskMapper {
    @Mapping(target = "floorPlanId", source = "floorPlan.id")
    DeskDTO toDTO(final Desk entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "floorPlan", ignore = true),
            @Mapping(target = "bookings", ignore = true)
    })
    Desk fromDTO(final CreateDeskDTO dto);
}
