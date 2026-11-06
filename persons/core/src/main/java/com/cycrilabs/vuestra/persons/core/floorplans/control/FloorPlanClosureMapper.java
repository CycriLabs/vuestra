package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanClosureDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlanClosure;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface FloorPlanClosureMapper {
    @Mapping(target = "floorPlanId", source = "floorPlan.id")
    FloorPlanClosureDTO toDTO(FloorPlanClosure entity);
}
