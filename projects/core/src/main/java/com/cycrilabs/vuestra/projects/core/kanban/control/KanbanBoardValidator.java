package com.cycrilabs.vuestra.projects.core.kanban.control;

import java.text.MessageFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

/**
 * Validates the rules of Kanban boards:
 * <ul>
 *     <li>a board uses the workflow of its project,</li>
 *     <li>the visible states of a board belong to the workflow of its project,</li>
 *     <li>updated swimlanes belong to the board and new swimlanes have a name and a filter
 *     string.</li>
 * </ul>
 */
public final class KanbanBoardValidator {
    private KanbanBoardValidator() {
    }

    /**
     * Validates that the given workflow is the workflow of the project.
     *
     * @param project the project of the board
     * @param workflowId the ID of the workflow requested for the board
     * @return the workflow of the project
     * @throws InvalidKanbanBoardException if the project has no workflow or a different one
     */
    public static Workflow validateWorkflow(final Project project, final UUID workflowId) {
        final Workflow workflow = project.getWorkflow();
        if (workflow == null) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "Project \"{0}\" has no workflow assigned yet. Assign a workflow before "
                            + "creating Kanban boards.", project.getTitle()));
        }
        if (!workflow.getId().equals(workflowId)) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "Workflow \"{0}\" is not the workflow of project \"{1}\".", workflowId,
                    project.getTitle()));
        }
        return workflow;
    }

    /**
     * Validates that all visible states belong to the workflow of the project of the board.
     *
     * @param workflow the workflow of the project of the board
     * @param visibleStateIds the IDs of the visible states, may be {@code null} or empty to show
     *                        all workflow states
     * @return the visible states in the given order
     * @throws InvalidKanbanBoardException if a state does not belong to the workflow
     */
    public static List<WorkflowState> validateVisibleStates(final Workflow workflow,
            final List<UUID> visibleStateIds) {
        if (visibleStateIds == null || visibleStateIds.isEmpty()) {
            return List.of();
        }
        final Map<UUID, WorkflowState> workflowStates = workflow.getStates()
                .stream()
                .collect(Collectors.toMap(WorkflowState::getId, Function.identity()));
        final List<UUID> unknownStateIds = visibleStateIds.stream()
                .filter(stateId -> !workflowStates.containsKey(stateId))
                .distinct()
                .toList();
        if (!unknownStateIds.isEmpty()) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "Visible states {0} do not belong to the workflow \"{1}\".",
                    unknownStateIds, workflow.getName()));
        }
        return visibleStateIds.stream()
                .map(workflowStates::get)
                .toList();
    }

    /**
     * Validates the swimlanes replacing the swimlanes of the board.
     *
     * @param board the board to update
     * @param swimlanes the swimlanes replacing the existing ones
     * @throws InvalidKanbanBoardException if a swimlane does not belong to the board, is listed
     *                                     twice, or a new swimlane has no name or filter string
     */
    public static void validateSwimlanes(final KanbanBoard board,
            final List<UpdateKanbanBoardSwimlaneDTO> swimlanes) {
        final Set<UUID> boardSwimlaneIds = board.getSwimlanes()
                .stream()
                .map(KanbanBoardSwimlane::getId)
                .collect(Collectors.toSet());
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
