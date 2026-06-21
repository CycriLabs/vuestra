package com.cycrilabs.vuestra.projects.core.milestones.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.projects.api.milestones.entity.CreateMilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.UpdateMilestoneDTO;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface MilestoneMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted", "project", "issues" })
    MilestoneDTO toDTO(final Milestone entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "closed", ignore = true),
            @Mapping(target = "issues", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    Milestone fromDTO(final CreateMilestoneDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "issues", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    void patchDTO(final UpdateMilestoneDTO dto, @MappingTarget final Milestone entity);
}
