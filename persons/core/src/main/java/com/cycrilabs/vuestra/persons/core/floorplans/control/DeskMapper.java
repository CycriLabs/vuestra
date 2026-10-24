package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DeskMapper {
    @Mapping(target = "floorPlanId", source = "floorPlan.id")
    @Mapping(target = "number", source = "deskNumber")
    DeskDTO toDTO(Desk entity);
}
