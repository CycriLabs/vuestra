package com.cycrilabs.vuestra.projects.core.sprints.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface SprintMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "project" })
    SprintDTO toDTO(final Sprint entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "state", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "projectId", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "goal", qualifiedByName = "blankToNull")
    })
    Sprint fromDTO(final CreateSprintDTO dto);

    /**
     * Fields that are {@code null} are kept, a blank goal removes the goal.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "state", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "projectId", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "goal", qualifiedByName = "blankToNull")
    })
    void patchEntity(final UpdateSprintDTO dto, @MappingTarget final Sprint entity);

    /**
     * Maps a blank goal to {@code null}, the sprint then has no goal.
     */
    @Named("blankToNull")
    default String blankToNull(final String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
