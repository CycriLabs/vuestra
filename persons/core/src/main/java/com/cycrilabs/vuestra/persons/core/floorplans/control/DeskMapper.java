package com.cycrilabs.vuestra.persons.core.floorplans.control;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import com.cycrilabs.vuestra.persons.api.floorplans.entity.DeskDTO;
import com.cycrilabs.vuestra.persons.core.floorplans.entity.Desk;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Team;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface DeskMapper {
    @Mapping(target = "floorPlanId", source = "floorPlan.id")
    @Mapping(target = "number", source = "deskNumber")
    @Mapping(target = "teamIds", source = "teams")
    DeskDTO toDTO(Desk entity);

    /**
     * IDs of the teams, ordered for stable responses.
     */
    default List<UUID> teamIds(final Set<Team> teams) {
        return teams.stream().map(Team::getId).sorted().toList();
    }
}
