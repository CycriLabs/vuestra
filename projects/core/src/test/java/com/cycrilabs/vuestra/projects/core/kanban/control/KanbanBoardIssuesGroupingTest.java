package com.cycrilabs.vuestra.projects.core.kanban.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardStateIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardSwimlaneIssuesDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

class KanbanBoardIssuesGroupingTest {
    private static final UUID OPEN = UUID.randomUUID();
    private static final UUID DONE = UUID.randomUUID();

    private static WorkflowState state(final String name, final Integer position) {
        final WorkflowState state = new WorkflowState();
        state.setId(UUID.randomUUID());
        state.setName(name);
        state.setPosition(position);
        return state;
    }

    private static KanbanBoardSwimlane swimlane(final String name, final String filterString,
            final Integer position) {
        final KanbanBoardSwimlane swimlane = new KanbanBoardSwimlane();
        swimlane.setId(UUID.randomUUID());
        swimlane.setName(name);
        swimlane.setFilterString(filterString);
        swimlane.setPosition(position);
        return swimlane;
    }

    private static IssueDTO issue(final String businessId, final UUID stateId,
            final String assignee, final IssueType type) {
        final IssueDTO issue = new IssueDTO();
        issue.setBusinessId(businessId);
        issue.setWorkflowStateId(stateId);
        issue.setAssignee(assignee);
        issue.setType(type);
        issue.setPriority(IssuePriority.NORMAL);
        return issue;
    }

    private static List<String> businessIds(final KanbanBoardSwimlaneIssuesDTO swimlane,
            final UUID stateId) {
        return swimlane.getStates()
                .stream()
                .filter(state -> state.getWorkflowStateId().equals(stateId))
                .flatMap(state -> state.getIssues().stream())
                .map(IssueDTO::getBusinessId)
                .toList();
    }

    @Test
    void usesTheVisibleStatesOrAllWorkflowStatesInWorkflowOrder() {
        final WorkflowState open = state("Open", 0);
        final WorkflowState inProgress = state("In Progress", 1);
        final WorkflowState done = state("Done", 2);
        final WorkflowState unpositioned = state("Archived", null);
        final List<WorkflowState> workflowStates = List.of(done, unpositioned, open, inProgress);

        assertThat(KanbanBoardIssuesGrouping.columns(List.of(), workflowStates))
                .containsExactly(open, inProgress, done, unpositioned);
        assertThat(KanbanBoardIssuesGrouping.columns(List.of(done, open), workflowStates))
                .containsExactly(open, done);
        assertThat(KanbanBoardIssuesGrouping.columns(List.of(), List.of())).isEmpty();
    }

    @Test
    void putsIssuesIntoTheFirstMatchingSwimlaneInPositionOrder() {
        final KanbanBoardSwimlane bugs = swimlane("Bugs", "type:BUG", 1);
        final KanbanBoardSwimlane mine = swimlane("Mine", "assignee:jdoe", 0);

        final KanbanBoardIssuesDTO result = KanbanBoardIssuesGrouping.group(
                List.of(OPEN, DONE), List.of(bugs, mine), List.of(
                        issue("P-1", OPEN, "jdoe", IssueType.BUG),
                        issue("P-2", OPEN, "amy", IssueType.BUG),
                        issue("P-3", DONE, null, IssueType.FEATURE),
                        issue("P-4", DONE, "jdoe", IssueType.FEATURE),
                        issue("P-5", DONE, "amy", IssueType.BUG)));

        assertThat(result.getSwimlanes())
                .extracting(KanbanBoardSwimlaneIssuesDTO::getSwimlaneId)
                .containsExactly(mine.getId(), bugs.getId(), null);
        final KanbanBoardSwimlaneIssuesDTO mineLane = result.getSwimlanes().get(0);
        final KanbanBoardSwimlaneIssuesDTO bugsLane = result.getSwimlanes().get(1);
        final KanbanBoardSwimlaneIssuesDTO defaultLane = result.getSwimlanes().get(2);
        assertThat(mineLane.getName()).isEqualTo("Mine");
        assertThat(defaultLane.getName()).isNull();
        assertThat(businessIds(mineLane, OPEN)).containsExactly("P-1");
        assertThat(businessIds(mineLane, DONE)).containsExactly("P-4");
        assertThat(businessIds(bugsLane, OPEN)).containsExactly("P-2");
        assertThat(businessIds(bugsLane, DONE)).containsExactly("P-5");
        assertThat(businessIds(defaultLane, OPEN)).isEmpty();
        assertThat(businessIds(defaultLane, DONE)).containsExactly("P-3");
    }

    @Test
    void listsEveryColumnInEverySwimlaneInColumnOrder() {
        final KanbanBoardIssuesDTO result = KanbanBoardIssuesGrouping.group(
                List.of(DONE, OPEN), List.of(swimlane("Bugs", "type:BUG", 0)), List.of());

        assertThat(result.getSwimlanes()).hasSize(2)
                .allSatisfy(swimlane -> assertThat(swimlane.getStates())
                        .extracting(KanbanBoardStateIssuesDTO::getWorkflowStateId)
                        .containsExactly(DONE, OPEN))
                .allSatisfy(swimlane -> assertThat(swimlane.getStates())
                        .allSatisfy(state -> assertThat(state.getIssues()).isEmpty()));
    }

    @Test
    void putsAllIssuesIntoTheDefaultSwimlaneOfBoardsWithoutSwimlanes() {
        final KanbanBoardIssuesDTO result = KanbanBoardIssuesGrouping.group(
                List.of(OPEN, DONE), List.of(), List.of(
                        issue("P-1", OPEN, "jdoe", IssueType.BUG),
                        issue("P-2", OPEN, null, IssueType.STORY),
                        issue("P-3", UUID.randomUUID(), null, IssueType.STORY)));

        assertThat(result.getSwimlanes()).singleElement()
                .satisfies(swimlane -> {
                    assertThat(swimlane.getSwimlaneId()).isNull();
                    assertThat(businessIds(swimlane, OPEN)).containsExactly("P-1", "P-2");
                    assertThat(businessIds(swimlane, DONE)).isEmpty();
                });
    }

    @Test
    void rejectsSwimlanesWithAnInvalidFilter() {
        assertThatThrownBy(() -> KanbanBoardIssuesGrouping.group(List.of(OPEN),
                List.of(swimlane("Legacy", "john", 0)), List.of()))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("Swimlane \"Legacy\" has an invalid filter")
                .hasMessageContaining("is not of the form key:value");
    }

    @Test
    void loadsAllIssuesInTheColumnsOfBoardsWithoutFilter() {
        for (final String filterString : new String[] { null, "", " \t " }) {
            final IssuesRequestDTO request = KanbanBoardIssuesGrouping.issuesRequest(
                    List.of(OPEN, DONE), filterString);

            assertThat(request.getTop()).isZero();
            assertThat(request.getWorkflowStates()).containsExactlyInAnyOrder(OPEN, DONE);
            assertThat(request.getAssignees()).isEmpty();
            assertThat(request.getTypes()).isEmpty();
            assertThat(request.getPriorities()).isEmpty();
        }
    }

    @Test
    void loadsTheIssuesInTheColumnsMatchingTheBoardFilter() {
        final IssuesRequestDTO request = KanbanBoardIssuesGrouping.issuesRequest(List.of(OPEN),
                "assignee:jdoe,amy type:bug priority:HIGH,URGENT");

        assertThat(request.getTop()).isZero();
        assertThat(request.getWorkflowStates()).containsExactly(OPEN);
        assertThat(request.getAssignees()).containsExactlyInAnyOrder("jdoe", "amy");
        assertThat(request.getTypes()).containsExactly(IssueType.BUG);
        assertThat(request.getPriorities())
                .containsExactlyInAnyOrder(IssuePriority.HIGH, IssuePriority.URGENT);
    }

    @Test
    void rejectsBoardsWithAnInvalidFilter() {
        assertThatThrownBy(() -> KanbanBoardIssuesGrouping.issuesRequest(List.of(OPEN),
                "milestone:v1"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("The board has an invalid filter")
                .hasMessageContaining("unknown key \"milestone\"");
    }
}
