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

import com.cycrilabs.vuestra.projects.api.kanban.boundary.ProjectKanbanBoardsService;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.CreateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.KanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardDTO;
import com.cycrilabs.vuestra.projects.api.kanban.entity.UpdateKanbanBoardSwimlaneDTO;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoardSwimlane;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ProjectKanbanBoardsServiceImpl implements ProjectKanbanBoardsService {
    private final KanbanBoardsRepository repository;
    private final KanbanBoardMapper mapper;
    private final ProjectsRepository projectsRepository;

    @Override
    public KanbanBoardDTO create(@NotNull final String projectSlug,
            @NotNull final CreateKanbanBoardDTO payload) throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        final Workflow workflow = KanbanBoardValidator.validateWorkflow(project,
                payload.getWorkflowId());
        final List<WorkflowState> visibleStates =
                KanbanBoardValidator.validateVisibleStates(workflow, payload.getVisibleStateIds());

        final KanbanBoard entity = mapper.fromDTO(payload);
        entity.setProject(project);
        entity.replaceVisibleStates(visibleStates);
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
    public void update(@NotNull final String projectSlug, @NotNull final UUID boardId,
            @NotNull final UpdateKanbanBoardDTO payload) throws DataNotFoundException {
        final KanbanBoard entity = repository.findOne(projectSlug, boardId);
        final List<WorkflowState> visibleStates = payload.getVisibleStateIds() == null
                ? null
                : KanbanBoardValidator.validateVisibleStates(entity.getProject().getWorkflow(),
                        payload.getVisibleStateIds());
        if (payload.getSwimlanes() != null) {
            KanbanBoardValidator.validateSwimlanes(entity, payload.getSwimlanes());
        }

        mapper.patchDTO(payload, entity);
        if (visibleStates != null) {
            entity.replaceVisibleStates(visibleStates);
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
                mapper.patchDTO(swimlane, newSwimlane);
                entity.addSwimlane(newSwimlane);
            } else {
                mapper.patchDTO(swimlane, existingSwimlanes.get(swimlane.getId()));
            }
        }
    }
}
