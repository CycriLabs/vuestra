package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.time.DayOfWeek;
import java.util.EnumSet;
import java.util.Set;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskType;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.FloorPlan;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI, uses = DeskMapper.class,
        imports = { FloorPlanLayouts.class, DeskType.class })
public interface FloorPlanMapper {
    /**
     * The floor plan with layout and desks.
     */
    @Mapping(target = "organizationId", source = "organization.id")
    @Mapping(target = "deskCount", expression = "java(count(entity, DeskType.DESK))")
    @Mapping(target = "parkingSpaceCount",
            expression = "java(count(entity, DeskType.PARKING_SPACE))")
    @Mapping(target = "meetingRoomCount", expression = "java(count(entity, DeskType.MEETING_ROOM))")
    @Mapping(target = "floors", expression = "java(FloorPlanLayouts.floors(entity.getLayout()))")
    @Mapping(target = "closures", ignore = true)
    @Mapping(target = "teamIds", source = "teams")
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
    @Mapping(target = "bookableWeekdays", source = "entity.bookableWeekdays")
    @Mapping(target = "capacityPercent", source = "entity.capacityPercent")
    @Mapping(target = "opensAt", source = "entity.opensAt")
    @Mapping(target = "closesAt", source = "entity.closesAt")
    @Mapping(target = "teamIds", source = "entity.teams")
    @Mapping(target = "hiddenFromOthers", source = "entity.hiddenFromOthers")
    @Mapping(target = "creator", source = "entity.creator")
    @Mapping(target = "created", source = "entity.created")
    @Mapping(target = "updated", source = "entity.updated")
    @Mapping(target = "floors", expression = "java(FloorPlanLayouts.floors(entity.getLayout()))")
    @Mapping(target = "layout", ignore = true)
    @Mapping(target = "desks", ignore = true)
    @Mapping(target = "closures", ignore = true)
    FloorPlanDTO toSummaryDTO(FloorPlan entity, long deskCount, long parkingSpaceCount,
            long meetingRoomCount);

    /**
     * Number of desks of the type.
     */
    default long count(final FloorPlan floorPlan, final DeskType type) {
        return floorPlan.getDesks().stream().filter(desk -> desk.getType() == type).count();
    }

    /**
     * Weekdays in the order of the week.
     */
    default Set<DayOfWeek> weekdays(final Set<DayOfWeek> days) {
        if (days == null) {
            return null;
        }
        return days.isEmpty() ? EnumSet.noneOf(DayOfWeek.class) : EnumSet.copyOf(days);
    }
}
