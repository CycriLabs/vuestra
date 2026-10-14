package com.cycrilabs.vuestra.projects.core.workflows.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.workflows.boundary.WorkflowsRepository;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class WorkflowsServiceImplTest {
    private static CreateWorkflowStateDTO state(final String name) {
        final CreateWorkflowStateDTO state = new CreateWorkflowStateDTO();
        state.setName(name);
        return state;
    }

    private static WorkflowState stateNamed(final Workflow workflow, final String name) {
        return workflow.getStates()
                .stream()
                .filter(state -> state.getName().equals(name))
                .findFirst()
                .orElseThrow();
    }

    @Test
    void movesVisibleStatesOfKanbanBoardsIntoTheReplacedStatesByName()
            throws DataNotFoundException {
        final Workflow workflow = new Workflow();
        workflow.setId(UUID.randomUUID());
        workflow.setName("Default");
        for (final String name : List.of("Open", "In Progress", "Done")) {
            final WorkflowState state = new WorkflowState();
            state.setId(UUID.randomUUID());
            state.setName(name);
            workflow.addState(state);
        }
        final KanbanBoard board = new KanbanBoard();
        board.replaceVisibleStates(List.of(stateNamed(workflow, "Done"),
                stateNamed(workflow, "In Progress"), stateNamed(workflow, "Open")));

        final WorkflowsServiceImpl service = new WorkflowsServiceImpl(
                new WorkflowsRepository(null) {
                    @Override
                    public Workflow findById(final UUID id) {
                        return workflow;
                    }
                },
                new WorkflowMapperImpl(),
                new KanbanBoardsRepository(null) {
                    @Override
                    public List<KanbanBoard> findAllByWorkflow(final Workflow boardWorkflow) {
                        return boardWorkflow == workflow ? List.of(board) : List.of();
                    }
                });

        final UpdateWorkflowDTO payload = new UpdateWorkflowDTO();
        payload.setName("Default");
        payload.setStates(List.of(state("Open"), state("Review"), state("Done")));
        service.update(workflow.getId(), payload);

        assertThat(workflow.getStates()).extracting(WorkflowState::getName)
                .containsExactly("Open", "Review", "Done");
        assertThat(board.getVisibleStates()).containsExactly(stateNamed(workflow, "Done"),
                stateNamed(workflow, "Open"));
    }
}
