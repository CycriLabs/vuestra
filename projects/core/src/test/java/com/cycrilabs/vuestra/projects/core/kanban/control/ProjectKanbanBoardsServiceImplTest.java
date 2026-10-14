package com.cycrilabs.vuestra.projects.core.kanban.control;

import static com.cycrilabs.vuestra.projects.core.kanban.control.KanbanBoardValidatorTest.project;
import static com.cycrilabs.vuestra.projects.core.kanban.control.KanbanBoardValidatorTest.swimlane;
import static com.cycrilabs.vuestra.projects.core.kanban.control.KanbanBoardValidatorTest.workflow;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class ProjectKanbanBoardsServiceImplTest {
    private final List<KanbanBoard> boards = new ArrayList<>();
    private Workflow workflow;
    private Project project;
    private ProjectKanbanBoardsServiceImpl service;

    @BeforeEach
    void setUp() {
        workflow = workflow("Open", "In Progress", "Done");
        project = project(workflow);
        service = new ProjectKanbanBoardsServiceImpl(new InMemoryKanbanBoardsRepository(),
                new KanbanBoardMapperImpl(), new InMemoryProjectsRepository());
    }

    private UUID stateId(final int index) {
        return workflow.getStates().get(index).getId();
    }

    private WorkflowState state(final int index) {
        return workflow.getStates().get(index);
    }

    private static CreateKanbanBoardSwimlaneDTO createSwimlane(final String name,
            final String filterString, final Integer position) {
        final CreateKanbanBoardSwimlaneDTO swimlane = new CreateKanbanBoardSwimlaneDTO();
        swimlane.setName(name);
        swimlane.setFilterString(filterString);
        swimlane.setPosition(position);
        return swimlane;
    }

    private CreateKanbanBoardDTO createBoard(final List<UUID> visibleStateIds) {
        final CreateKanbanBoardDTO board = new CreateKanbanBoardDTO();
        board.setName("Team board");
        board.setDescription("Board of the team");
        board.setWorkflowId(workflow.getId());
        board.setVisibleStateIds(visibleStateIds);
        board.setSwimlanes(List.of(createSwimlane("Bugs", "type:BUG", 0),
                createSwimlane("Mine", "assignee:john", 1)));
        return board;
    }

    private KanbanBoard persistedBoard() throws DataNotFoundException {
        service.create(project.getSlug(), createBoard(List.of(stateId(0), stateId(2))));
        final KanbanBoard board = boards.getFirst();
        board.setId(UUID.randomUUID());
        board.getSwimlanes().forEach(swimlane -> swimlane.setId(UUID.randomUUID()));
        return board;
    }

    @Test
    void createsBoardOfTheProject() throws DataNotFoundException {
        final KanbanBoardDTO board = service.create(project.getSlug(),
                createBoard(List.of(stateId(2), stateId(0), stateId(2))));

        assertThat(board.getName()).isEqualTo("Team board");
        assertThat(board.getDescription()).isEqualTo("Board of the team");
        assertThat(board.getProjectId()).isEqualTo(project.getId());
        assertThat(board.getWorkflowId()).isEqualTo(workflow.getId());
        assertThat(board.getVisibleStateIds()).containsExactly(stateId(2), stateId(0));
        assertThat(board.getSwimlanes())
                .extracting(KanbanBoardSwimlaneDTO::getName,
                        KanbanBoardSwimlaneDTO::getFilterString,
                        KanbanBoardSwimlaneDTO::getPosition)
                .containsExactly(
                        tuple("Bugs", "type:BUG", 0),
                        tuple("Mine", "assignee:john", 1));
        assertThat(boards).singleElement()
                .satisfies(entity -> {
                    assertThat(entity.getProject()).isSameAs(project);
                    assertThat(entity.getSwimlanes())
                            .allSatisfy(swimlane -> assertThat(swimlane.getBoard())
                                    .isSameAs(entity));
                });
    }

    @Test
    void createsBoardShowingAllStatesWithoutVisibleStates() throws DataNotFoundException {
        final CreateKanbanBoardDTO payload = createBoard(null);
        payload.setSwimlanes(null);

        final KanbanBoardDTO board = service.create(project.getSlug(), payload);

        assertThat(board.getVisibleStateIds()).isEmpty();
        assertThat(board.getSwimlanes()).isEmpty();
    }

    @Test
    void rejectsBoardsWithVisibleStatesOfAnotherWorkflow() {
        final UUID foreignState = workflow("Open").getStates().getFirst().getId();

        assertThatThrownBy(() -> service.create(project.getSlug(),
                createBoard(List.of(stateId(0), foreignState))))
                .isInstanceOf(InvalidKanbanBoardException.class);
        assertThat(boards).isEmpty();
    }

    @Test
    void rejectsBoardsOfUnknownProjects() {
        assertThatThrownBy(() -> service.create("unknown", createBoard(null)))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void readsBoardsOfTheProject() throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();

        assertThat(service.read(project.getSlug(), PageRequestDTO.builder().build())
                .getData()).extracting(KanbanBoardDTO::getId)
                .containsExactly(board.getId());
        assertThat(service.read(project.getSlug(), board.getId()).getId())
                .isEqualTo(board.getId());
    }

    @Test
    void updatesBoardConfiguration() throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();
        final KanbanBoardSwimlane bugs = board.getSwimlanes().get(0);
        final KanbanBoardSwimlane mine = board.getSwimlanes().get(1);

        final UpdateKanbanBoardDTO payload = new UpdateKanbanBoardDTO();
        payload.setName("Renamed");
        payload.setVisibleStateIds(List.of(stateId(1)));
        payload.setSwimlanes(List.of(
                swimlane(mine.getId(), "Assigned to me", null),
                swimlane(null, "Features", "type:FEATURE")));
        service.update(project.getSlug(), board.getId(), payload);

        assertThat(board.getName()).isEqualTo("Renamed");
        assertThat(board.getDescription()).isEqualTo("Board of the team");
        assertThat(board.getVisibleStates()).containsExactly(state(1));
        assertThat(board.getSwimlanes()).doesNotContain(bugs)
                .extracting(KanbanBoardSwimlane::getName, KanbanBoardSwimlane::getFilterString)
                .containsExactly(
                        tuple("Assigned to me", "assignee:john"),
                        tuple("Features", "type:FEATURE"));
        assertThat(board.getSwimlanes().get(0)).isSameAs(mine);
        assertThat(board.getSwimlanes().get(1).getBoard()).isSameAs(board);
    }

    @Test
    void keepsVisibleStatesAndSwimlanesNotInTheUpdate() throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();

        final UpdateKanbanBoardDTO payload = new UpdateKanbanBoardDTO();
        payload.setDescription("Updated");
        service.update(project.getSlug(), board.getId(), payload);

        assertThat(board.getDescription()).isEqualTo("Updated");
        assertThat(board.getVisibleStates()).containsExactly(state(0), state(2));
        assertThat(board.getSwimlanes()).hasSize(2);
    }

    @Test
    void clearsVisibleStatesAndSwimlanesWithEmptyLists() throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();

        final UpdateKanbanBoardDTO payload = new UpdateKanbanBoardDTO();
        payload.setVisibleStateIds(List.of());
        payload.setSwimlanes(List.of());
        service.update(project.getSlug(), board.getId(), payload);

        assertThat(board.getVisibleStates()).isEmpty();
        assertThat(board.getSwimlanes()).isEmpty();
    }

    @Test
    void validatesVisibleStatesAgainstTheCurrentWorkflowOfTheProject()
            throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();
        final UUID oldState = stateId(0);
        final Workflow newWorkflow = workflow("Open", "Done");
        project.setWorkflow(newWorkflow);

        final UpdateKanbanBoardDTO payload = new UpdateKanbanBoardDTO();
        payload.setVisibleStateIds(List.of(oldState));
        assertThatThrownBy(() -> service.update(project.getSlug(), board.getId(), payload))
                .isInstanceOf(InvalidKanbanBoardException.class);

        payload.setVisibleStateIds(List.of(newWorkflow.getStates().get(1).getId()));
        service.update(project.getSlug(), board.getId(), payload);

        assertThat(board.getVisibleStates()).containsExactly(newWorkflow.getStates().get(1));
        assertThat(service.read(project.getSlug(), board.getId()).getWorkflowId())
                .isEqualTo(newWorkflow.getId());
    }

    @Test
    void rejectsInvalidUpdatesWithoutChangingTheBoard() throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();
        final UUID foreignState = workflow("Open").getStates().getFirst().getId();

        final UpdateKanbanBoardDTO payload = new UpdateKanbanBoardDTO();
        payload.setName("Renamed");
        payload.setVisibleStateIds(List.of(foreignState));
        assertThatThrownBy(() -> service.update(project.getSlug(), board.getId(), payload))
                .isInstanceOf(InvalidKanbanBoardException.class);

        payload.setVisibleStateIds(null);
        payload.setSwimlanes(List.of(swimlane(UUID.randomUUID(), "Other", "type:BUG")));
        assertThatThrownBy(() -> service.update(project.getSlug(), board.getId(), payload))
                .isInstanceOf(InvalidKanbanBoardException.class);

        assertThat(board.getName()).isEqualTo("Team board");
        assertThat(board.getVisibleStates()).containsExactly(state(0), state(2));
        assertThat(board.getSwimlanes()).hasSize(2);
    }

    @Test
    void deletesBoards() throws DataNotFoundException {
        final KanbanBoard board = persistedBoard();

        service.delete(project.getSlug(), board.getId());

        assertThat(board.isDeleted()).isTrue();
        assertThatThrownBy(() -> service.read(project.getSlug(), board.getId()))
                .isInstanceOf(DataNotFoundException.class);
    }

    private class InMemoryProjectsRepository extends ProjectsRepository {
        InMemoryProjectsRepository() {
            super(null);
        }

        @Override
        public Project findBySlug(final String slug) throws DataNotFoundException {
            if (!project.getSlug().equals(slug)) {
                throw new DataNotFoundException(
                        MessageFormat.format("Project \"{0}\" not found.", slug));
            }
            return project;
        }
    }

    private class InMemoryKanbanBoardsRepository extends KanbanBoardsRepository {
        InMemoryKanbanBoardsRepository() {
            super(null);
        }

        @Override
        public void persistBoard(final KanbanBoard entity) {
            boards.add(entity);
        }

        @Override
        public KanbanBoard findOne(final String projectSlug, final UUID boardId)
                throws DataNotFoundException {
            return boards.stream()
                    .filter(board -> !board.isDeleted()
                            && board.getId().equals(boardId)
                            && board.getProject().getSlug().equals(projectSlug))
                    .findFirst()
                    .orElseThrow(() -> new DataNotFoundException("Kanban board not found."));
        }

        @Override
        public List<KanbanBoard> findByFilter(final String projectSlug,
                final PageRequestDTO requestParams) {
            return boards.stream()
                    .filter(board -> !board.isDeleted()
                            && board.getProject().getSlug().equals(projectSlug))
                    .toList();
        }

        @Override
        public Long countByFilter(final String projectSlug) {
            return Long.valueOf(findByFilter(projectSlug, null).size());
        }
    }
}
