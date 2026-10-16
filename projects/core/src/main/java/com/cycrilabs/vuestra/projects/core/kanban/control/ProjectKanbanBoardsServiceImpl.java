package com.cycrilabs.vuestra.projects.core.kanban.control;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsService;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.InvalidKanbanBoardException;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardIssuesDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.control.IssueMapper;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardColumnSetting;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ProjectKanbanBoardsServiceImpl implements ProjectKanbanBoardsService {
    private final KanbanBoardsRepository repository;
    private final KanbanBoardMapper mapper;
    private final ProjectsRepository projectsRepository;
    private final IssuesRepository issuesRepository;
    private final IssueMapper issueMapper;
    private final RequestExecutionContext requestExecutionContext;

    /**
     * The rules are checked before anything is written, so a violated rule does not need to mark
     * the transaction for rollback. Within the transaction of a calling process, the process can
     * then report the violation as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidKanbanBoardException.class)
    public KanbanBoardDTO create(@NotNull final String projectSlug,
            @NotNull final CreateKanbanBoardDTO payload) throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        final Workflow workflow = project.getWorkflow();
        KanbanBoardValidator.validateWorkflow(project.getTitle(),
                workflow == null ? null : workflow.getId(), payload.getWorkflowId());
        final List<WorkflowState> visibleStates = KanbanBoardValidator.validateVisibleStates(
                workflow.getStates(), payload.getVisibleStateIds());
        final List<KanbanBoardColumnSetting> columnSettings =
                KanbanBoardValidator.validateColumnSettings(workflow.getStates(),
                        payload.getColumnSettings());
        KanbanBoardValidator.validateNewSwimlanes(payload.getSwimlanes());

        final KanbanBoard entity = mapper.fromDTO(payload);
        entity.setProject(project);
        entity.replaceVisibleStates(visibleStates);
        entity.replaceColumnSettings(columnSettings);
        if (payload.getSwimlanes() != null) {
            for (final CreateKanbanBoardSwimlaneDTO swimlane : payload.getSwimlanes()) {
                entity.addSwimlane(mapper.fromDTO(swimlane));
            }
        }

        repository.persistBoard(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<KanbanBoardDTO> read(@NotNull final String projectSlug,
            @NotNull final PageRequestDTO requestParams) {
        final List<KanbanBoardDTO> boards = repository.findByFilter(projectSlug, requestParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long boardsCount = repository.countByFilter(projectSlug);
        return new ListDTO<>(boards, boardsCount);
    }

    @Override
    public KanbanBoardDTO read(@NotNull final String projectSlug, @NotNull final UUID boardId)
            throws DataNotFoundException {
        return mapper.toDTO(repository.findOne(projectSlug, boardId));
    }

    @Override
    public KanbanBoardIssuesDTO readIssues(@NotNull final String projectSlug,
            @NotNull final UUID boardId) throws DataNotFoundException {
        final KanbanBoard board = repository.findOne(projectSlug, boardId);
        final List<UUID> columnStateIds = KanbanBoardIssuesGrouping.columns(
                        board.getVisibleStates(), workflowStates(board.getProject().getWorkflow()))
                .stream()
                .map(WorkflowState::getId)
                .toList();
        final List<IssueDTO> issues = columnStateIds.isEmpty()
                ? List.of()
                : issuesRepository.findByFilter(projectSlug, IssuesRequestDTO.builder()
                                // a non-positive top loads all issues of the board
                                .top(0)
                                .workflowStates(Set.copyOf(columnStateIds))
                                .build())
                        .map(issueMapper::toDTO)
                        .toList();
        return KanbanBoardIssuesGrouping.group(columnStateIds, board.getSwimlanes(), issues);
    }

    /**
     * In validate only mode, the changes are checked but not applied. The rules are checked before
     * anything is written, see {@link #create}.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidKanbanBoardException.class)
    public void update(@NotNull final String projectSlug, @NotNull final UUID boardId,
            @NotNull final UpdateKanbanBoardDTO payload) throws DataNotFoundException {
        final KanbanBoard entity = repository.findOne(projectSlug, boardId);
        final List<WorkflowState> workflowStates =
                workflowStates(entity.getProject().getWorkflow());
        final List<WorkflowState> visibleStates = payload.getVisibleStateIds() == null
                ? null
                : KanbanBoardValidator.validateVisibleStates(workflowStates,
                        payload.getVisibleStateIds());
        final List<KanbanBoardColumnSetting> columnSettings = payload.getColumnSettings() == null
                ? null
                : KanbanBoardValidator.validateColumnSettings(workflowStates,
                        payload.getColumnSettings());
        if (payload.getSwimlanes() != null) {
            KanbanBoardValidator.validateSwimlanes(swimlaneIds(entity), payload.getSwimlanes());
        }
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        mapper.patchEntity(payload, entity);
        if (visibleStates != null) {
            entity.replaceVisibleStates(visibleStates);
        }
        if (columnSettings != null) {
            entity.replaceColumnSettings(columnSettings);
        }
        if (payload.getSwimlanes() != null) {
            replaceSwimlanes(entity, payload.getSwimlanes());
        }
    }

    @Override
    public void delete(@NotNull final String projectSlug, @NotNull final UUID boardId)
            throws DataNotFoundException {
        final KanbanBoard entity = repository.findOne(projectSlug, boardId);
        entity.setDeleted(true);
    }

    private static List<WorkflowState> workflowStates(final Workflow workflow) {
        return workflow == null ? List.of() : workflow.getStates();
    }

    private static Set<UUID> swimlaneIds(final KanbanBoard entity) {
        return entity.getSwimlanes()
                .stream()
                .map(KanbanBoardSwimlane::getId)
                .collect(Collectors.toSet());
    }

    /**
     * Replace the swimlanes of the board: swimlanes with an ID are updated, swimlanes without an
     * ID are created and existing swimlanes missing in the list are deleted.
     */
    private void replaceSwimlanes(final KanbanBoard entity,
            final List<UpdateKanbanBoardSwimlaneDTO> swimlanes) {
        final Set<UUID> keptSwimlaneIds = swimlanes.stream()
                .map(UpdateKanbanBoardSwimlaneDTO::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        entity.getSwimlanes().removeIf(swimlane -> !keptSwimlaneIds.contains(swimlane.getId()));

        final Map<UUID, KanbanBoardSwimlane> existingSwimlanes = entity.getSwimlanes()
                .stream()
                .collect(Collectors.toMap(KanbanBoardSwimlane::getId, Function.identity()));
        for (final UpdateKanbanBoardSwimlaneDTO swimlane : swimlanes) {
            if (swimlane.getId() == null) {
                final KanbanBoardSwimlane newSwimlane = new KanbanBoardSwimlane();
                mapper.patchEntity(swimlane, newSwimlane);
                entity.addSwimlane(newSwimlane);
            } else {
                mapper.patchEntity(swimlane, existingSwimlanes.get(swimlane.getId()));
            }
        }
    }
}
