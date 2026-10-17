package com.cycrilabs.vuestra.projects.core.kanban.control;

import java.util.UUID;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardColumnSettingDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardColumnSetting;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface KanbanBoardMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "deleted", "project" })
    @Mapping(target = "projectId", source = "project.id")
    @Mapping(target = "workflowId", source = "project.workflow.id")
    @Mapping(target = "visibleStateIds", source = "visibleStates")
    KanbanBoardDTO toDTO(final KanbanBoard entity);

    @Mapping(target = "stateId", source = "state.id")
    KanbanBoardColumnSettingDTO toDTO(final KanbanBoardColumnSetting entity);

    default UUID toStateId(final WorkflowState state) {
        return state.getId();
    }

    @BeanMapping(ignoreUnmappedSourceProperties = { "workflowId", "visibleStateIds", "columnSettings",
            "swimlanes" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "visibleStates", ignore = true),
            @Mapping(target = "columnSettings", ignore = true),
            @Mapping(target = "swimlanes", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "filterString", qualifiedByName = "blankToNull")
    })
    KanbanBoard fromDTO(final CreateKanbanBoardDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "visibleStateIds", "columnSettings", "swimlanes" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "deleted", ignore = true),
            @Mapping(target = "project", ignore = true),
            @Mapping(target = "visibleStates", ignore = true),
            @Mapping(target = "columnSettings", ignore = true),
            @Mapping(target = "swimlanes", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true),
            @Mapping(target = "filterString", qualifiedByName = "blankToNull")
    })
    void patchEntity(final UpdateKanbanBoardDTO dto, @MappingTarget final KanbanBoard entity);

    /**
     * Maps a blank board filter string to {@code null}, the board then shows all issues of the
     * project.
     */
    @Named("blankToNull")
    default String blankToNull(final String filterString) {
        return filterString == null || filterString.isBlank() ? null : filterString;
    }

    @BeanMapping(ignoreUnmappedSourceProperties = { "board" })
    KanbanBoardSwimlaneDTO toDTO(final KanbanBoardSwimlane entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "board", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    KanbanBoardSwimlane fromDTO(final CreateKanbanBoardSwimlaneDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
            ignoreUnmappedSourceProperties = { "id" })
    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "board", ignore = true),
            @Mapping(target = "creator", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    void patchEntity(final UpdateKanbanBoardSwimlaneDTO dto,
            @MappingTarget final KanbanBoardSwimlane entity);
}
