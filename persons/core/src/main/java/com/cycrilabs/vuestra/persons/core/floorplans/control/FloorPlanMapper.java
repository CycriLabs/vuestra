package com.cycrilabs.vuestra.persons.core.floorplans.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = DeskMapper.class,
        imports = FloorPlanLayouts.class)
public interface FloorPlanMapper {
    /**
     * The floor plan with layout and desks.
     */
    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "deskCount", expression = "java(entity.getDesks().size())")
    @Mapping(target = "floors", expression = "java(FloorPlanLayouts.floors(entity.getLayout()))")
    FloorPlanDTO toDTO(FloorPlan entity);

    /**
     * The floor plan without layout and desks, for lists.
     */
    @BeanMapping(ignoreUnmappedSourceProperties = { "layout", "desks" })
    @Mapping(target = "organizationId", source = "entity.organization.id")
    @Mapping(target = "id", source = "entity.id")
    @Mapping(target = "name", source = "entity.name")
    @Mapping(target = "building", source = "entity.building")
    @Mapping(target = "version", source = "entity.version")
    @Mapping(target = "creator", source = "entity.creator")
    @Mapping(target = "created", source = "entity.created")
    @Mapping(target = "updated", source = "entity.updated")
    @Mapping(target = "floors", expression = "java(FloorPlanLayouts.floors(entity.getLayout()))")
    @Mapping(target = "layout", ignore = true)
    @Mapping(target = "desks", ignore = true)
    FloorPlanDTO toSummaryDTO(FloorPlan entity, long deskCount);
}
