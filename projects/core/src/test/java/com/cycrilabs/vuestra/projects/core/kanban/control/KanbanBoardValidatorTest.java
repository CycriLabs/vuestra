package com.cycrilabs.vuestra.projects.core.kanban.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

class KanbanBoardValidatorTest {
    static Workflow workflow(final String... stateNames) {
        final Workflow workflow = new Workflow();
        workflow.setId(UUID.randomUUID());
        workflow.setName("Default");
        for (int i = 0; i < stateNames.length; i++) {
            final WorkflowState state = new WorkflowState();
            state.setId(UUID.randomUUID());
            state.setName(stateNames[i]);
            state.setPosition(i);
            workflow.addState(state);
        }
        return workflow;
    }

    static Project project(final Workflow workflow) {
        final Project project = new Project();
        project.setId(UUID.randomUUID());
        project.setTitle("Vuestra");
        project.setSlug("vuestra");
        project.setWorkflow(workflow);
        return project;
    }

    static UpdateKanbanBoardSwimlaneDTO swimlane(final UUID id, final String name,
            final String filterString) {
        final UpdateKanbanBoardSwimlaneDTO swimlane = new UpdateKanbanBoardSwimlaneDTO();
        swimlane.setId(id);
        swimlane.setName(name);
        swimlane.setFilterString(filterString);
        return swimlane;
    }

    private static KanbanBoard boardWithSwimlane(final UUID swimlaneId) {
        final KanbanBoard board = new KanbanBoard();
        final KanbanBoardSwimlane swimlane = new KanbanBoardSwimlane();
        swimlane.setId(swimlaneId);
        swimlane.setName("Bugs");
        swimlane.setFilterString("type:BUG");
        board.addSwimlane(swimlane);
        return board;
    }

    @Test
    void acceptsTheWorkflowOfTheProject() {
        final Workflow workflow = workflow("Open", "Done");

        assertThat(KanbanBoardValidator.validateWorkflow(project(workflow), workflow.getId()))
                .isSameAs(workflow);
    }

    @Test
    void rejectsAnotherWorkflowThanTheOneOfTheProject() {
        final Project project = project(workflow("Open", "Done"));

        assertThatThrownBy(() -> KanbanBoardValidator.validateWorkflow(project,
                workflow("Open").getId()))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("is not the workflow of project");
        assertThatThrownBy(() -> KanbanBoardValidator.validateWorkflow(project, null))
                .isInstanceOf(InvalidKanbanBoardException.class);
    }

    @Test
    void rejectsProjectsWithoutWorkflow() {
        final Project project = project(null);

        assertThatThrownBy(() -> KanbanBoardValidator.validateWorkflow(project,
                UUID.randomUUID()))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("has no workflow assigned");
    }

    @Test
    void acceptsVisibleStatesOfTheWorkflow() {
        final Workflow workflow = workflow("Open", "In Progress", "Done");
        final UUID inProgress = workflow.getStates().get(1).getId();
        final UUID done = workflow.getStates().get(2).getId();

        assertThatCode(() -> KanbanBoardValidator.validateVisibleStates(workflow,
                List.of(done, inProgress))).doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateVisibleStates(workflow, List.of()))
                .doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateVisibleStates(workflow, null))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsVisibleStatesOfAnotherWorkflow() {
        final Workflow workflow = workflow("Open", "Done");
        final UUID open = workflow.getStates().getFirst().getId();
        final UUID foreignState = workflow("Open").getStates().getFirst().getId();

        assertThatThrownBy(() -> KanbanBoardValidator.validateVisibleStates(workflow,
                List.of(open, foreignState)))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining(foreignState.toString())
                .hasMessageNotContaining(open.toString());
    }

    @Test
    void acceptsExistingAndNewSwimlanes() {
        final UUID swimlaneId = UUID.randomUUID();
        final KanbanBoard board = boardWithSwimlane(swimlaneId);

        assertThatCode(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(swimlaneId, null, null),
                swimlane(null, "Mine", "assignee:john"))))
                .doesNotThrowAnyException();
        assertThatCode(() -> KanbanBoardValidator.validateSwimlanes(board, List.of()))
                .doesNotThrowAnyException();
    }

    @Test
    void rejectsSwimlanesOfOtherBoards() {
        final KanbanBoard board = boardWithSwimlane(UUID.randomUUID());

        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(UUID.randomUUID(), "Bugs", "type:BUG"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("does not belong to the board");
    }

    @Test
    void rejectsSwimlanesListedTwice() {
        final UUID swimlaneId = UUID.randomUUID();
        final KanbanBoard board = boardWithSwimlane(swimlaneId);

        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(swimlaneId, "Bugs", "type:BUG"),
                swimlane(swimlaneId, "Features", "type:FEATURE"))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("more than once");
    }

    @Test
    void rejectsIncompleteOrBlankSwimlanes() {
        final UUID swimlaneId = UUID.randomUUID();
        final KanbanBoard board = boardWithSwimlane(swimlaneId);

        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(null, "Mine", null))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("require a name and a filter string");
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(null, null, "assignee:john"))))
                .isInstanceOf(InvalidKanbanBoardException.class);
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(swimlaneId, " ", null))))
                .isInstanceOf(InvalidKanbanBoardException.class)
                .hasMessageContaining("must not be blank");
        assertThatThrownBy(() -> KanbanBoardValidator.validateSwimlanes(board, List.of(
                swimlane(null, "Mine", ""))))
                .isInstanceOf(InvalidKanbanBoardException.class);
    }
}
