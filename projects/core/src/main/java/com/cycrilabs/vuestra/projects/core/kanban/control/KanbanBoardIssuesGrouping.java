package com.cycrilabs.vuestra.projects.core.kanban.control;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardStateIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardSwimlaneIssuesDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

/**
 * Groups the issues of a Kanban board by swimlane and workflow state. The grouping works on data
 * loaded by the caller and does not access the database.
 */
public final class KanbanBoardIssuesGrouping {
    private static final Comparator<WorkflowState> WORKFLOW_ORDER = Comparator.comparing(
            WorkflowState::getPosition, Comparator.nullsLast(Comparator.naturalOrder()));
    private static final Comparator<KanbanBoardSwimlane> SWIMLANE_ORDER = Comparator.comparing(
            KanbanBoardSwimlane::getPosition, Comparator.nullsLast(Comparator.naturalOrder()));

    private KanbanBoardIssuesGrouping() {
    }

    /**
     * Returns the columns of a board: its visible states or, if it has none, all states of the
     * project's workflow, in workflow order.
     *
     * @param visibleStates  the visible states of the board
     * @param workflowStates the states of the project's workflow
     * @return the workflow states shown as columns
     */
    public static List<WorkflowState> columns(final List<WorkflowState> visibleStates,
            final List<WorkflowState> workflowStates) {
        return (visibleStates.isEmpty() ? workflowStates : visibleStates).stream()
                .sorted(WORKFLOW_ORDER)
                .toList();
    }

    /**
     * Groups the issues by swimlane and workflow state. Each issue is put into the first swimlane
     * in position order whose filter it matches, or into the default swimlane, which follows the
     * board's swimlanes, if it matches none. Every swimlane lists all columns, even those without
     * issues. Issues in a state that is not a column are left out.
     *
     * @param columnStateIds the IDs of the workflow states shown as columns, in column order
     * @param swimlanes      the swimlanes of the board
     * @param issues         the issues to group, in the order they are listed within a cell
     * @return the grouped issues
     * @throws InvalidKanbanBoardException if the filter string of a swimlane is invalid
     */
    public static KanbanBoardIssuesDTO group(final List<UUID> columnStateIds,
            final List<KanbanBoardSwimlane> swimlanes, final List<IssueDTO> issues) {
        final List<KanbanBoardSwimlane> orderedSwimlanes = swimlanes.stream()
                .sorted(SWIMLANE_ORDER)
                .toList();
        final List<SwimlaneFilter> filters = orderedSwimlanes.stream()
                .map(KanbanBoardIssuesGrouping::parseFilter)
                .toList();
        final List<Map<UUID, List<IssueDTO>>> lanes = new ArrayList<>();
        for (int i = 0; i <= orderedSwimlanes.size(); i++) {
            final Map<UUID, List<IssueDTO>> cells = new LinkedHashMap<>();
            columnStateIds.forEach(stateId -> cells.put(stateId, new ArrayList<>()));
            lanes.add(cells);
        }

        for (final IssueDTO issue : issues) {
            int lane = 0;
            while (lane < filters.size() && !filters.get(lane).matches(issue)) {
                lane++;
            }
            final List<IssueDTO> cell = lanes.get(lane).get(issue.getWorkflowStateId());
            if (cell != null) {
                cell.add(issue);
            }
        }

        final List<KanbanBoardSwimlaneIssuesDTO> result = new ArrayList<>();
        for (int i = 0; i < orderedSwimlanes.size(); i++) {
            final KanbanBoardSwimlane swimlane = orderedSwimlanes.get(i);
            result.add(toSwimlaneIssues(swimlane.getId(), swimlane.getName(), lanes.get(i)));
        }
        result.add(toSwimlaneIssues(null, null, lanes.getLast()));

        final KanbanBoardIssuesDTO dto = new KanbanBoardIssuesDTO();
        dto.setSwimlanes(result);
        return dto;
    }

    private static SwimlaneFilter parseFilter(final KanbanBoardSwimlane swimlane) {
        try {
            return SwimlaneFilter.parse(swimlane.getFilterString());
        } catch (final InvalidKanbanBoardException e) {
            throw new InvalidKanbanBoardException(MessageFormat.format(
                    "Swimlane \"{0}\" has an invalid filter, update the board to fix it. {1}",
                    swimlane.getName(), e.getMessage()));
        }
    }

    private static KanbanBoardSwimlaneIssuesDTO toSwimlaneIssues(final UUID swimlaneId,
            final String name, final Map<UUID, List<IssueDTO>> cells) {
        final KanbanBoardSwimlaneIssuesDTO dto = new KanbanBoardSwimlaneIssuesDTO();
        dto.setSwimlaneId(swimlaneId);
        dto.setName(name);
        dto.setStates(cells.entrySet()
                .stream()
                .map(cell -> {
                    final KanbanBoardStateIssuesDTO state = new KanbanBoardStateIssuesDTO();
                    state.setWorkflowStateId(cell.getKey());
                    state.setIssues(cell.getValue());
                    return state;
                })
                .toList());
        return dto;
    }
}
