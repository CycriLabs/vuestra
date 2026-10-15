package com.cycrilabs.vuestra.projects.core.kanban.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

class KanbanBoardValidatorTest {
    private static List<WorkflowState> states(final String... stateNames) {
        return Arrays.stream(stateNames)
                .map(name -> {
                    final WorkflowState state = new WorkflowState();
                    state.setId(UUID.randomUUID());
                    state.setName(name);
                    return state;
                })
                .toList();
    }

    private static UpdateKanbanBoardSwimlaneDTO swimlane(final UUID id, final String name,
            final String filterString) {
        final UpdateKanbanBoardSwimlaneDTO swimlane = new UpdateKanbanBoardSwimlaneDTO();
        swimlane.setId(id);
        swimlane.setName(name);
        swimlane.setFilterString(filterString);
        return swimlane;
    }

    @Test
    void acceptsTheWorkflowOfTheProject() {
        final UUID workflowId = UUID.randomUUID();

        assertThatCode(() -> KanbanBoardValidator.validateWorkflow("Vuestra", workflowId,
                workflowId)).doesNotThrowAnyException();
    }

    @Test
    void rejectsAnotherWorkflowThanTheOneOfTheProject() {
        final UUID workflowId = UUID.randomUUID();

        assertThatThrownBy(() -> KanbanBoardValidator.validateWorkflow("Vuestra", workflowId,
                UUID.randomUUID()))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("is not the workflow of project");
        assertThatThrownBy(() -> KanbanBoardValidator.validateWorkflow("Vuestra", workflowId,
                null))
                .isInstanceOf(InvalidKanbanBoardException.class);
    }

    @Test
    void rejectsProjectsWithoutWorkflow() {
        assertThatThrownBy(() -> KanbanBoardValidator.validateWorkflow("Vuestra", null,
                UUID.randomUUID()))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("has no workflow assigned");
    }

    @Test
    void returnsTheVisibleStatesOfTheWorkflowInTheGivenOrder() {
        final List<WorkflowState> states = states("Open", "In Progress", "Done");
        final WorkflowState inProgress = states.get(1);
        final WorkflowState done = states.get(2);

        assertThat(KanbanBoardValidator.validateVisibleStates(states,
                List.of(done.getId(), inProgress.getId()))).containsExactly(done, inProgress);
        assertThat(KanbanBoardValidator.validateVisibleStates(states, List.of())).isEmpty();
        assertThat(KanbanBoardValidator.validateVisibleStates(states, null)).isEmpty();
    }

    @Test
    void rejectsVisibleStatesOfAnotherWorkflow() {
        final List<WorkflowState> states = states("Open", "Done");
        final UUID open = states.getFirst().getId();
        final UUID foreignState = states("Open").getFirst().getId();

        assertThatThrownBy(() -> KanbanBoardValidator.validateVisibleStates(states,
                List.of(open, foreignState)))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining(foreignState.toString())
                .hasMessageNotContaining(open.toString());
        assertThatThrownBy(() -> KanbanBoardValidator.validateVisibleStates(List.of(),
                List.of(open)))
                .isInstanceOf(InvalidKanbanBoardException.class);
    }

    @Test
    void acceptsExistingAndNewSwimlanes() {
        final UUID swimlaneId = UUID.randomUUID();

        assertThatCode(() -> KanbanBoardValidator.validateSwimlanes(Set.of(swimlaneId), List.of(
                swimlane(swimlaneId, null, null),
                swimlane(null, "Mine", "assignee:john"))))
                .doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateSwimlanes(Set.of(swimlaneId),
                List.of())).doesNotThrowAnyException();
    }

    @Test
    void rejectsSwimlanesOfOtherBoards() {
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(
                Set.of(UUID.randomUUID()), List.of(swimlane(UUID.randomUUID(), "Bugs",
                        "type:BUG"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("does not belong to the board");
    }

    @Test
    void rejectsSwimlanesListedTwice() {
        final UUID swimlaneId = UUID.randomUUID();

        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(Set.of(swimlaneId),
                List.of(swimlane(swimlaneId, "Bugs", "type:BUG"),
                        swimlane(swimlaneId, "Features", "type:FEATURE"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("more than once");
    }

    @Test
    void rejectsIncompleteOrBlankSwimlanes() {
        final UUID swimlaneId = UUID.randomUUID();
        final Set<UUID> boardSwimlaneIds = Set.of(swimlaneId);

        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(boardSwimlaneIds,
                List.of(swimlane(null, "Mine", null))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("require a name and a filter string");
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(boardSwimlaneIds,
                List.of(swimlane(null, null, "assignee:john"))))
                .isInstanceOf(InvalidKanbanBoardException.class);
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(boardSwimlaneIds,
                List.of(swimlane(swimlaneId, " ", null))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must not be blank");
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(boardSwimlaneIds,
                List.of(swimlane(null, "Mine", ""))))
                .isInstanceOf(InvalidKanbanBoardException.class);
    }
}
