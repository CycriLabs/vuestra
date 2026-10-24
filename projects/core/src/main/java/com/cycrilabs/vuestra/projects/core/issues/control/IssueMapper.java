package com.cycrilabs.vuestra.projects.core.issues.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.control.MilestoneMapper;
import com.cycrilabs.vuestra.projects.core.projects.control.ProjectMapper;
import com.cycrilabs.vuestra.projects.core.workflows.control.WorkflowMapper;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI,
        uses = { ProjectMapper.class, MilestoneMapper.class, WorkflowMapper.class })
public interface IssueMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted", "workflowStateId", "sprint" })
    @Mapping(target = "parentId", source = "parent.id")
    @Mapping(target = "workflowStateId", source = "workflowState.id")
    IssueDTO toDTO(final Issue entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "project", "milestoneId", "parentId",
            "workflowStateId", "sprintId" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "milestone", ignore = true),
            @Mapping(target = "parent", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "workflowState", ignore = true),
            @Mapping(target = "workflowStateId", ignore = true),
            @Mapping(target = "sprint", ignore = true),
            @Mapping(target = "sprintId", ignore = true),
            @Mapping(target = "rank", ignore = true)
    })
    Issue fromDTO(final CreateIssueDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "milestoneId", "parentId", "workflowStateId",
                    "sprintId" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "milestone", ignore = true),
            @Mapping(target = "parent", ignore = true),
            @Mapping(target = "businessId", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "workflowState", ignore = true),
            @Mapping(target = "workflowStateId", ignore = true),
            @Mapping(target = "sprint", ignore = true),
            @Mapping(target = "sprintId", ignore = true),
            @Mapping(target = "rank", ignore = true)
    })
    void patchDTO(final UpdateIssueDTO dto, @MappingTarget final Issue entity);
}
