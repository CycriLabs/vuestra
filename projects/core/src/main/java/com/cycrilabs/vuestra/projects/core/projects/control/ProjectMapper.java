package com.cycrilabs.vuestra.projects.core.projects.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface ProjectMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted", "issues", "milestones", "workflow",
            "ownership", "aclEntries" })
    @Mappings(value = {
            @Mapping(target = "ownerType", source = "ownership.ownerType"),
            @Mapping(target = "ownerId", source = "ownership.ownerId"),
            @Mapping(target = "myPermission", ignore = true)
    })
    ProjectDTO toDTO(final Project entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "workflowId", "organizationId", "visibility",
            "ownerType", "ownerId", "entries" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "ownership", ignore = true),
            @Mapping(target = "visibility", ignore = true),
            @Mapping(target = "aclEntries", ignore = true),
            @Mapping(target = "slug", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "milestones", ignore = true),
            @Mapping(target = "issues", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "workflow", ignore = true),
            @Mapping(target = "workflowId", ignore = true)
    })
    Project fromDTO(final CreateProjectDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "workflowId" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "issuePatternId", ignore = true),
            @Mapping(target = "slug", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "issues", ignore = true),
            @Mapping(target = "milestones", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "workflow", ignore = true),
            @Mapping(target = "workflowId", ignore = true),
            @Mapping(target = "ownership", ignore = true),
            @Mapping(target = "visibility", ignore = true),
            @Mapping(target = "aclEntries", ignore = true)
    })
    void patchDTO(final UpdateProjectDTO dto, @MappingTarget final Project entity);
}
