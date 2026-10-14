package com.cycrilabs.vuestra.projects.core.projects.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.boundary.WorkflowsRepository;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class ProjectsServiceImplTest {
    private static Workflow workflow(final String... stateNames) {
        final Workflow workflow = new Workflow();
        workflow.setId(UUID.randomUUID());
        for (final String stateName : stateNames) {
            final WorkflowState state = new WorkflowState();
            state.setId(UUID.randomUUID());
            state.setName(stateName);
            workflow.addState(state);
        }
        return workflow;
    }

    private static KanbanBoard board(final Project project, final List<WorkflowState> states) {
        final KanbanBoard board = new KanbanBoard();
        board.setProject(project);
        board.replaceVisibleStates(states);
        return board;
    }

    @Test
    void movesVisibleStatesOfKanbanBoardsIntoTheNewWorkflowByName()
            throws DataNotFoundException {
        final Workflow oldWorkflow = workflow("Open", "In Progress", "Done");
        final Workflow newWorkflow = workflow("Done", "Open", "Review");
        final Project project = new Project();
        project.setSlug("vuestra");
        project.setWorkflow(oldWorkflow);
        final KanbanBoard board = board(project, List.of(oldWorkflow.getStates().get(2),
                oldWorkflow.getStates().get(1), oldWorkflow.getStates().get(0)));
        final KanbanBoard deletedBoard = board(project, List.of(oldWorkflow.getStates().get(0)));
        deletedBoard.setDeleted(true);
        final KanbanBoard unmatchedBoard = board(project,
                List.of(oldWorkflow.getStates().get(1)));

        final ProjectsServiceImpl service = new ProjectsServiceImpl(
                new ProjectsRepository(null) {
                    @Override
                    public Project findBySlug(final String slug) {
                        return project;
                    }
                },
                new WorkflowsRepository(null) {
                    @Override
                    public Workflow findById(final UUID id) {
                        return newWorkflow;
                    }
                },
                new KanbanBoardsRepository(null) {
                    @Override
                    public List<KanbanBoard> findAllByProject(final Project boardProject) {
                        return boardProject == project
                                ? List.of(board, deletedBoard, unmatchedBoard)
                                : List.of();
                    }
                },
                new ProjectMapperImpl());

        final UpdateProjectDTO payload = new UpdateProjectDTO();
        payload.setWorkflowId(newWorkflow.getId());
        service.update("vuestra", payload);

        assertThat(project.getWorkflow()).isSameAs(newWorkflow);
        assertThat(board.getVisibleStates()).containsExactly(newWorkflow.getStates().get(0),
                newWorkflow.getStates().get(1));
        assertThat(deletedBoard.getVisibleStates())
                .containsExactly(newWorkflow.getStates().get(1));
        assertThat(unmatchedBoard.getVisibleStates()).isEmpty();
    }
}
