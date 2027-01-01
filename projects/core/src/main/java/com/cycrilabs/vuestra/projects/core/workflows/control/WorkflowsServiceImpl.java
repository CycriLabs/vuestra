package com.cycrilabs.vuestra.projects.core.workflows.control;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.InvalidWorkflowException;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.core.access.control.WorkflowAccessRules;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.boundary.WorkflowsRepository;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowTransition;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class WorkflowsServiceImpl implements WorkflowsService {
    private final WorkflowsRepository repository;
    private final WorkflowMapper mapper;
    private final ProjectsRepository projectsRepository;
    private final KanbanBoardsRepository kanbanBoardsRepository;
    private final IssuesRepository issuesRepository;

    @Override
    @Transactional(dontRollbackOn = InvalidWorkflowException.class)
    public WorkflowDTO create(@NotNull final CreateWorkflowDTO workflow)
            throws DuplicateEntityKeyException {
        WorkflowValidator.validateTransitions(workflow.getTransitions(),
                WorkflowValidator.validateStates(workflow.getStates()));

        final Workflow entity = mapper.fromDTO(workflow);
        workflow.getStates().forEach(state -> entity.addState(mapper.fromDTO(state)));
        addTransitions(entity, workflow.getTransitions());

        repository.persistWorkflow(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<WorkflowDTO> read(@NotNull final PageRequestDTO requestParams,
            @NotNull final AccessContext context, final boolean managesWorkflows) {
        final List<Workflow> workflows =
                repository.findByFilter(requestParams, context, managesWorkflows);
        final Map<UUID, List<Project>> projects =
                projectsRepository.findAllByWorkflows(workflows);
        final List<WorkflowDTO> dtos = workflows.stream()
                .map(workflow -> toDTO(workflow,
                        projects.getOrDefault(workflow.getId(), List.of()), context,
                        managesWorkflows))
                .toList();
        return new ListDTO<>(dtos, repository.countByFilter(context, managesWorkflows));
    }

    @Override
    public WorkflowDTO read(@NotNull final UUID id, @NotNull final AccessContext context,
            final boolean managesWorkflows) throws DataNotFoundException {
        final Workflow workflow = repository.findById(id);
        final List<Project> projects = projectsRepository.findAllByWorkflow(workflow);
        WorkflowAccessRules.requireRead(workflow, projects, context, managesWorkflows);
        return toDTO(workflow, projects, context, managesWorkflows);
    }

    /**
     * Updates a workflow. States are matched by name: a state that is sent again keeps its ID and
     * gets the new values, so issues and boards still refer to it. The other states are removed,
     * which is rejected while issues refer to them. Deleted issues do not count, they are moved
     * to the initial state of the updated workflow. If no states are sent, the workflow keeps its
     * states; an empty list is rejected. If no transitions are sent, the ones between the
     * remaining states are kept.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidWorkflowException.class)
    public void update(@NotNull final UUID id, @NotNull final UpdateWorkflowDTO workflow)
            throws DataNotFoundException {
        final Workflow entity = repository.findById(id);
        final Set<String> stateNames = workflow.getStates() != null
                ? WorkflowValidator.validateStates(workflow.getStates())
                : entity.stateNames();
        if (workflow.getTransitions() != null) {
            WorkflowValidator.validateTransitions(workflow.getTransitions(), stateNames);
        }

        final List<WorkflowState> removedStates = entity.findStatesExcept(stateNames);
        WorkflowValidator.validateRemovedStates(
                issuesRepository.findNamesOfUsedStates(removedStates));

        mapper.patchDTO(workflow, entity);

        // Hibernate deletes after it inserts and updates, so the old transitions have to be gone
        // before their states are removed and before the same transitions are added again
        if (workflow.getTransitions() != null) {
            entity.getTransitions().clear();
        } else {
            entity.removeTransitionsOf(removedStates);
        }
        repository.flush();

        if (workflow.getStates() != null) {
            workflow.getStates().forEach(state -> addOrUpdateState(entity, state));
        }
        if (workflow.getTransitions() != null) {
            addTransitions(entity, workflow.getTransitions());
        }

        if (!removedStates.isEmpty()) {
            // the new states have to be stored before issues can refer to them, and the queries
            // have to run before the removal, as they may flush it
            repository.flush();
            issuesRepository.moveDeletedIssues(removedStates,
                    entity.resolveInitialStateExcept(removedStates));
            final List<KanbanBoard> boards = kanbanBoardsRepository.findAllByWorkflow(entity);
            entity.getStates().removeAll(removedStates);
            boards.forEach(board -> board.migrateStates(entity));
        }
    }

    @Override
    public void delete(@NotNull final UUID id) throws DataNotFoundException {
        final Workflow entity = repository.findById(id);
        entity.setDeleted(true);
    }

    @Override
    public ListDTO<WorkflowTransitionDTO> getValidTransitions(@NotNull final UUID workflowId,
            @NotNull final UUID stateId, @NotNull final AccessContext context,
            final boolean managesWorkflows) throws DataNotFoundException {
        final Workflow workflow = repository.findById(workflowId);
        WorkflowAccessRules.requireRead(workflow, projectsRepository.findAllByWorkflow(workflow),
                context, managesWorkflows);
        final WorkflowState state = workflow.getStates()
                .stream()
                .filter(s -> s.getId().equals(stateId))
                .findFirst()
                .orElseThrow(() -> new DataNotFoundException("State not found in workflow"));

        final List<WorkflowTransitionDTO> transitions = workflow.getValidTransitionsFrom(state)
                .stream()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(transitions, Long.valueOf(transitions.size()));
    }

    private WorkflowDTO toDTO(final Workflow workflow, final List<Project> projects,
            final AccessContext context, final boolean managesWorkflows) {
        final WorkflowDTO dto = mapper.toDTO(workflow);
        dto.setAttachable(WorkflowAccessRules.isAttachable(workflow, projects, context,
                managesWorkflows));
        return dto;
    }

    private void addOrUpdateState(final Workflow entity, final CreateWorkflowStateDTO dto) {
        final WorkflowState existingState = entity.findStateByName(dto.getName());
        if (existingState != null) {
            mapper.updateEntity(dto, existingState);
        } else {
            entity.addState(mapper.fromDTO(dto));
        }
    }

    private void addTransitions(final Workflow entity,
            final List<CreateWorkflowTransitionDTO> transitions) {
        for (final CreateWorkflowTransitionDTO dto : transitions) {
            final WorkflowTransition transition = mapper.fromDTO(dto);
            transition.setFromState(entity.findStateByName(dto.getFromStateName()));
            transition.setToState(entity.findStateByName(dto.getToStateName()));
            entity.addTransition(transition);
        }
    }
}
