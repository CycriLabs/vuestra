package com.cycrilabs.vuestra.projects.core.kanban.control;

import java.text.MessageFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardColumnSettingDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardColumnSetting;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

/**
 * Validates the rules of Kanban boards. The checks work on data loaded by the caller and do not
 * access the database. The rules are:
 * <ul>
 *     <li>a board uses the workflow of its project,</li>
 *     <li>the visible states of a board belong to the workflow of its project,</li>
 *     <li>the column settings of a board belong to states of the workflow of its project, one
 *     per state, and their WIP limits are positive,</li>
 *     <li>updated swimlanes belong to the board and new swimlanes have a name and a filter
 *     string,</li>
 *     <li>the filter strings of the board, if any, and of its swimlanes follow the
 *     {@link SwimlaneFilter} syntax.</li>
 * </ul>
 */
public final class KanbanBoardValidator {
    private KanbanBoardValidator() {
    }

    /**
     * Validates that the given workflow is the workflow of the project.
     *
     * @param projectTitle the title of the project of the board
     * @param projectWorkflowId the ID of the project's workflow, {@code null} if the project has
     *                          no workflow
     * @param workflowId the ID of the workflow requested for the board
     * @throws InvalidKanbanBoardException if the project has no workflow or a different one
     */
    public static void validateWorkflow(final String projectTitle, final UUID projectWorkflowId,
            final UUID workflowId) {
        if (projectWorkflowId == null) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "Project \"{0}\" has no workflow assigned yet. Assign a workflow before "
                            + "creating Kanban boards.", projectTitle));
        }
        if (!projectWorkflowId.equals(workflowId)) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "Workflow \"{0}\" is not the workflow of project \"{1}\".", workflowId,
                    projectTitle));
        }
    }

    /**
     * Validates that all visible states belong to the workflow of the project of the board.
     *
     * @param workflowStates the states of the workflow of the project of the board
     * @param visibleStateIds the IDs of the visible states, may be {@code null} or empty to show
     *                        all workflow states
     * @return the visible states in the given order
     * @throws InvalidKanbanBoardException if a state does not belong to the workflow
     */
    public static List<WorkflowState> validateVisibleStates(
            final List<WorkflowState> workflowStates, final List<UUID> visibleStateIds) {
        if (visibleStateIds == null || visibleStateIds.isEmpty()) {
            return List.of();
        }
        final Map<UUID, WorkflowState> workflowStatesById = byId(workflowStates);
        validateStatesBelongToWorkflow(workflowStatesById, visibleStateIds, "Visible states");
        return visibleStateIds.stream()
                .map(workflowStatesById::get)
                .toList();
    }

    /**
     * Validates that the column settings belong to states of the workflow of the project of the
     * board, that each state has at most one column setting and that the WIP limits are positive.
     *
     * @param workflowStates the states of the workflow of the project of the board
     * @param columnSettings the column settings, may be {@code null} or empty for no settings
     * @return the column settings in the given order
     * @throws InvalidKanbanBoardException if a column setting is invalid
     */
    public static List<KanbanBoardColumnSetting> validateColumnSettings(
            final List<WorkflowState> workflowStates,
            final List<KanbanBoardColumnSettingDTO> columnSettings) {
        if (columnSettings == null || columnSettings.isEmpty()) {
            return List.of();
        }
        final Set<UUID> seenStateIds = new HashSet<>();
        for (final KanbanBoardColumnSettingDTO columnSetting : columnSettings) {
            if (columnSetting == null) {
                throw new InvalidKanbanBoardException("Column settings must not be null.");
            }
            final UUID stateId = columnSetting.getStateId();
            if (stateId == null) {
                throw new InvalidKanbanBoardException("Column settings require a state.");
            }
            if (!seenStateIds.add(stateId)) {
                throw new InvalidKanbanBoardException(MessageFormat.format(
                        "Column setting state \"{0}\" is listed more than once.", stateId));
            }
            if (columnSetting.getWipLimit() != null && columnSetting.getWipLimit() <= 0) {
                throw new InvalidKanbanBoardException(MessageFormat.format(
                        "The WIP limit of column setting state \"{0}\" must be positive.",
                        stateId));
            }
        }
        final Map<UUID, WorkflowState> workflowStatesById = byId(workflowStates);
        validateStatesBelongToWorkflow(workflowStatesById, columnSettings.stream()
                .map(KanbanBoardColumnSettingDTO::getStateId)
                .toList(), "Column setting states");
        return columnSettings.stream()
                .map(columnSetting -> {
                    final KanbanBoardColumnSetting entity = new KanbanBoardColumnSetting();
                    entity.setState(workflowStatesById.get(columnSetting.getStateId()));
                    entity.setWipLimit(columnSetting.getWipLimit());
                    return entity;
                })
                .toList();
    }

    private static Map<UUID, WorkflowState> byId(final List<WorkflowState> workflowStates) {
        return workflowStates.stream()
                .collect(Collectors.toMap(WorkflowState::getId, Function.identity()));
    }

    private static void validateStatesBelongToWorkflow(
            final Map<UUID, WorkflowState> workflowStatesById, final List<UUID> stateIds,
            final String label) {
        final List<UUID> unknownStateIds = stateIds.stream()
                .filter(stateId -> !workflowStatesById.containsKey(stateId))
                .distinct()
                .toList();
        if (!unknownStateIds.isEmpty()) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "{0} {1} do not belong to the workflow of the project.", label,
                    unknownStateIds));
        }
    }

    /**
     * Validates the filter string of a board, which limits the issues shown on the board.
     *
     * @param filterString the filter string of the board, may be {@code null} or blank to show
     *                     all issues of the project
     * @throws InvalidKanbanBoardException if the filter string does not follow the
     *                                     {@link SwimlaneFilter} syntax
     */
    public static void validateFilterString(final String filterString) {
        if (filterString != null && !filterString.isBlank()) {
            SwimlaneFilter.parse(filterString);
        }
    }

    /**
     * Validates the swimlanes of a new board.
     *
     * @param swimlanes the swimlanes of the new board, may be {@code null}
     * @throws InvalidKanbanBoardException if a swimlane is {@code null} or its filter string does
     *                                     not follow the {@link SwimlaneFilter} syntax
     */
    public static void validateNewSwimlanes(final List<CreateKanbanBoardSwimlaneDTO> swimlanes) {
        if (swimlanes == null) {
            return;
        }
        for (final CreateKanbanBoardSwimlaneDTO swimlane : swimlanes) {
            if (swimlane == null) {
                throw new InvalidKanbanBoardException("Swimlanes must not be null.");
            }
            SwimlaneFilter.parse(swimlane.getFilterString());
        }
    }

    /**
     * Validates the swimlanes replacing the swimlanes of the board.
     *
     * @param boardSwimlaneIds the IDs of the existing swimlanes of the board
     * @param swimlanes the swimlanes replacing the existing ones
     * @throws InvalidKanbanBoardException if a swimlane does not belong to the board, is listed
     *                                     twice, a new swimlane has no name or filter string, or a
     *                                     filter string does not follow the {@link SwimlaneFilter}
     *                                     syntax
     */
    public static void validateSwimlanes(final Set<UUID> boardSwimlaneIds,
            final List<UpdateKanbanBoardSwimlaneDTO> swimlanes) {
        final Set<UUID> seenSwimlaneIds = new HashSet<>();
        for (final UpdateKanbanBoardSwimlaneDTO swimlane : swimlanes) {
            if (swimlane == null) {
                throw new InvalidKanbanBoardException("Swimlanes must not be null.");
            }
            final UUID swimlaneId = swimlane.getId();
            if (swimlaneId == null) {
                validateNewSwimlane(swimlane);
            } else if (!boardSwimlaneIds.contains(swimlaneId)) {
                throw new InvalidKanbanBoardException(MessageFormat.format(
                        "Swimlane \"{0}\" does not belong to the board.", swimlaneId));
            } else if (!seenSwimlaneIds.add(swimlaneId)) {
                throw new InvalidKanbanBoardException(MessageFormat.format(
                        "Swimlane \"{0}\" is listed more than once.", swimlaneId));
            }
            validateNotBlankIfPresent(swimlane.getName(), "name");
            validateNotBlankIfPresent(swimlane.getFilterString(), "filter string");
            if (swimlane.getFilterString() != null) {
                SwimlaneFilter.parse(swimlane.getFilterString());
            }
        }
    }

    private static void validateNewSwimlane(final UpdateKanbanBoardSwimlaneDTO swimlane) {
        if (swimlane.getName() == null || swimlane.getFilterString() == null) {
            throw new InvalidKanbanBoardException(
                    "New swimlanes require a name and a filter string.");
        }
    }

    private static void validateNotBlankIfPresent(final String value, final String field) {
        if (value != null && value.isBlank()) {
            throw new InvalidKanbanBoardException(
                    MessageFormat.format("The swimlane {0} must not be blank.", field));
        }
    }
}
