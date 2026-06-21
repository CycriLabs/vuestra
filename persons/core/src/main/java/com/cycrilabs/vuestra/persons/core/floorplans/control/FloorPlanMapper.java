package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.CreateFloorPlanDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = { DeskMapper.class })
public interface FloorPlanMapper {
    FloorPlanDTO toDTO(final FloorPlan entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "desks", ignore = true)
    })
    FloorPlan fromDTO(final CreateFloorPlanDTO dto);
}
