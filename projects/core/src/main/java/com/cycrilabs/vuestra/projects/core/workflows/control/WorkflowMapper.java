package com.cycrilabs.vuestra.projects.core.workflows.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.InheritConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowTransition;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface WorkflowMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted", "projects" })
    @Mapping(target = "attachable", ignore = true)
    WorkflowDTO toDTO(final Workflow entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "states", "transitions" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "states", ignore = true),
            @Mapping(target = "transitions", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "projects", ignore = true)
    })
    Workflow fromDTO(final CreateWorkflowDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "states", "transitions" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "states", ignore = true),
            @Mapping(target = "transitions", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "projects", ignore = true)
    })
    void patchDTO(final UpdateWorkflowDTO dto, @MappingTarget final Workflow entity);

    @BeanMapping(ignoreUnmappedSourceProperties = "workflow")
    WorkflowStateDTO toDTO(final WorkflowState entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "workflow", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "category", defaultValue = "TODO")
    })
    WorkflowState fromDTO(final CreateWorkflowStateDTO dto);

    /**
     * Replaces all values of an existing state, also by missing ones.
     */
    @InheritConfiguration
    void updateEntity(final CreateWorkflowStateDTO dto, @MappingTarget final WorkflowState entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "id", "workflow", "fromState", "toState" })
    @Mapping(target = "fromStateId", source = "fromState.id")
    @Mapping(target = "toStateId", source = "toState.id")
    WorkflowTransitionDTO toDTO(final WorkflowTransition entity);

    @BeanMapping(ignoreUnmappedSourceProperties = { "fromStateName", "toStateName" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "workflow", ignore = true),
            @Mapping(target = "fromState", ignore = true),
            @Mapping(target = "toState", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "creator", ignore = true)
    })
    WorkflowTransition fromDTO(final CreateWorkflowTransitionDTO dto);
}
