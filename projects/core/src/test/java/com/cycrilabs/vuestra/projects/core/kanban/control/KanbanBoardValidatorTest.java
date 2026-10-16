package com.cycrilabs.vuestra.projects.core.kanban.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardColumnSettingDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardColumnSetting;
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

    private static KanbanBoardColumnSettingDTO columnSetting(final UUID stateId,
            final Integer wipLimit) {
        final KanbanBoardColumnSettingDTO columnSetting = new KanbanBoardColumnSettingDTO();
        columnSetting.setStateId(stateId);
        columnSetting.setWipLimit(wipLimit);
        return columnSetting;
    }

    private static CreateKanbanBoardSwimlaneDTO newSwimlane(final String filterString) {
        final CreateKanbanBoardSwimlaneDTO swimlane = new CreateKanbanBoardSwimlaneDTO();
        swimlane.setName("Lane");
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

    @Test
    void returnsTheColumnSettingsOfTheWorkflowInTheGivenOrder() {
        final List<WorkflowState> states = states("Open", "In Progress", "Done");
        final WorkflowState inProgress = states.get(1);
        final WorkflowState done = states.get(2);

        final List<KanbanBoardColumnSetting> columnSettings =
                KanbanBoardValidator.validateColumnSettings(states, List.of(
                        columnSetting(done.getId(), null),
                        columnSetting(inProgress.getId(), 3)));

        assertThat(columnSettings).extracting(KanbanBoardColumnSetting::getState)
                .containsExactly(done, inProgress);
        assertThat(columnSettings).extracting(KanbanBoardColumnSetting::getWipLimit)
                .containsExactly(null, 3);
        assertThat(KanbanBoardValidator.validateColumnSettings(states, List.of())).isEmpty();
        assertThat(KanbanBoardValidator.validateColumnSettings(states, null)).isEmpty();
    }

    @Test
    void rejectsColumnSettingsOfAnotherWorkflow() {
        final List<WorkflowState> states = states("Open", "Done");
        final UUID open = states.getFirst().getId();
        final UUID foreignState = states("Open").getFirst().getId();

        assertThatThrownBy(() -> KanbanBoardValidator.validateColumnSettings(states,
                List.of(columnSetting(open, 2), columnSetting(foreignState, 2))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining(foreignState.toString())
                .hasMessageNotContaining(open.toString());
    }

    @Test
    void rejectsColumnSettingsListedTwiceForAState() {
        final List<WorkflowState> states = states("Open", "Done");
        final UUID open = states.getFirst().getId();

        assertThatThrownBy(() -> KanbanBoardValidator.validateColumnSettings(states,
                List.of(columnSetting(open, 2), columnSetting(open, 5))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("more than once");
    }

    @Test
    void rejectsIncompleteColumnSettingsOrNonPositiveWipLimits() {
        final List<WorkflowState> states = states("Open", "Done");
        final UUID open = states.getFirst().getId();

        assertThatThrownBy(() -> KanbanBoardValidator.validateColumnSettings(states,
                Arrays.asList(columnSetting(open, 2), null)))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must not be null");
        assertThatThrownBy(() -> KanbanBoardValidator.validateColumnSettings(states,
                List.of(columnSetting(null, 2))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("require a state");
        assertThatThrownBy(() -> KanbanBoardValidator.validateColumnSettings(states,
                List.of(columnSetting(open, 0))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must be positive");
    }

    @Test
    void rejectsSwimlanesWithAnInvalidFilterString() {
        final UUID swimlaneId = UUID.randomUUID();
        final Set<UUID> boardSwimlaneIds = Set.of(swimlaneId);

        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(boardSwimlaneIds,
                List.of(swimlane(null, "Mine", "assignee"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("Invalid filter");
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(boardSwimlaneIds,
                List.of(swimlane(swimlaneId, null, "type:TASK"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("Invalid filter");
    }

    @Test
    void acceptsNewBoardSwimlanesWithValidFilterStrings() {
        assertThatCode(() -> KanbanBoardValidator.validateNewSwimlanes(List.of(
                newSwimlane("assignee:jdoe priority:HIGH,URGENT type:BUG"),
                newSwimlane("type:feature")))).doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateNewSwimlanes(List.of()))
                .doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateNewSwimlanes(null))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsNewBoardSwimlanesWithAnInvalidFilterString() {
        assertThatThrownBy(() -> KanbanBoardValidator.validateNewSwimlanes(List.of(
                newSwimlane("type:BUG"), newSwimlane("status:OPEN"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("unknown key \"status\"");
        assertThatThrownBy(() -> KanbanBoardValidator.validateNewSwimlanes(
                Arrays.asList(newSwimlane("type:BUG"), null)))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must not be null");
    }

    @Test
    void acceptsBoardsWithoutOrWithAValidFilterString() {
        assertThatCode(() -> KanbanBoardValidator.validateFilterString(null))
                .doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateFilterString(" \t "))
                .doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateFilterString(
                "assignee:jdoe priority:HIGH,URGENT type:BUG")).doesNotThrowAnyException();
    }

    @Test
    void rejectsBoardsWithAnInvalidFilterString() {
        assertThatThrownBy(() -> KanbanBoardValidator.validateFilterString("type:BUG status:OPEN"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("Invalid filter \"type:BUG status:OPEN\"")
                .hasMessageContaining("unknown key \"status\"");
        assertThatThrownBy(() -> KanbanBoardValidator.validateFilterString("jdoe"))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("is not of the form key:value");
    }
}
