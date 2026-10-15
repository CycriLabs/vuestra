package com.cycrilabs.vuestra.projects.core.workflows.control;

import java.text.MessageFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.workflows.boundary.WorkflowsService;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.UpdateWorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.kanban.entity.KanbanBoard;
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
    private final KanbanBoardsRepository kanbanBoardsRepository;

    @Override
    public WorkflowDTO create(@NotNull final CreateWorkflowDTO workflow)
            throws DuplicateEntityKeyException {
        final Workflow entity = mapper.fromDTO(workflow);

        final Map<String, WorkflowState> stateMap = new HashMap<>();
        for (final CreateWorkflowStateDTO stateDTO : workflow.getStates()) {
            final WorkflowState state = mapper.fromDTO(stateDTO);
            entity.addState(state);
            stateMap.put(stateDTO.getName(), state);
        }

        for (final CreateWorkflowTransitionDTO transitionDTO : workflow.getTransitions()) {
            final WorkflowTransition transition = mapper.fromDTO(transitionDTO);
            final WorkflowState fromState = stateMap.get(transitionDTO.getFromStateName());
            final WorkflowState toState = stateMap.get(transitionDTO.getToStateName());
            if (fromState == null || toState == null) {
                throw new IllegalArgumentException(MessageFormat.format(
                        "Invalid state name in transition. FromState is ''{0}'', toState is ''{1}''",
                        fromState, toState));
            }
            transition.setFromState(fromState);
            transition.setToState(toState);
            entity.addTransition(transition);
        }

        repository.persistWorkflow(entity);
        return toDTO(entity);
    }

    @Override
    public ListDTO<WorkflowDTO> read(@NotNull final PageRequestDTO requestParams) {
        final List<WorkflowDTO> workflows =
                repository.findByFilter(requestParams)
                        .stream()
                        .map(this::toDTO)
                        .toList();
        final Long workflowsCount = repository.countByFilter(requestParams);
        return new ListDTO<>(workflows, workflowsCount);
    }

    @Override
    public WorkflowDTO read(@NotNull final UUID id) throws DataNotFoundException {
        final Workflow workflow = repository.findById(id);
        return toDTO(workflow);
    }

    @Override
    public void update(@NotNull final UUID id, @NotNull final UpdateWorkflowDTO workflow)
            throws DataNotFoundException {
        final Workflow entity = repository.findById(id);
        mapper.patchDTO(workflow, entity);

        // Build state map from existing states or new states
        final Map<String, WorkflowState> stateMap = new HashMap<>();

        if (workflow.getStates() != null) {
            final Map<KanbanBoard, List<String>> visibleStateNames = new HashMap<>();
            for (final KanbanBoard board : kanbanBoardsRepository.findAllByWorkflow(entity)) {
                visibleStateNames.put(board, board.visibleStateNames());
                board.replaceVisibleStates(null);
            }
            kanbanBoardsRepository.flush();
            entity.getStates().clear();
            for (final CreateWorkflowStateDTO stateDTO : workflow.getStates()) {
                final WorkflowState state = mapper.fromDTO(stateDTO);
                entity.addState(state);
                stateMap.put(stateDTO.getName(), state);
            }
            visibleStateNames.forEach(
                    (board, names) -> board.migrateVisibleStates(entity, names));
        } else {
            // Use existing states for transition validation
            for (final WorkflowState state : entity.getStates()) {
                stateMap.put(state.getName(), state);
            }
        }

        if (workflow.getTransitions() != null) {
            entity.getTransitions().clear();
            for (final CreateWorkflowTransitionDTO transitionDTO : workflow.getTransitions()) {
                final WorkflowTransition transition = mapper.fromDTO(transitionDTO);
                final WorkflowState fromState = stateMap.get(transitionDTO.getFromStateName());
                final WorkflowState toState = stateMap.get(transitionDTO.getToStateName());
                if (fromState == null || toState == null) {
                    throw new IllegalArgumentException("Invalid state name in transition");
                }
                transition.setFromState(fromState);
                transition.setToState(toState);
                entity.addTransition(transition);
            }
        }
    }

    @Override
    public void delete(@NotNull final UUID id) throws DataNotFoundException {
        final Workflow entity = repository.findById(id);
        entity.setDeleted(true);
    }

    @Override
    public ListDTO<WorkflowTransitionDTO> getValidTransitions(@NotNull final UUID workflowId,
            @NotNull final UUID stateId) throws DataNotFoundException {
        final Workflow workflow = repository.findById(workflowId);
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

    private WorkflowDTO toDTO(final Workflow entity) {
        final WorkflowDTO dto = mapper.toDTO(entity);
        dto.setStates(entity.getStates().stream().map(mapper::toDTO).toList());
        final List<WorkflowTransitionDTO> transitions = entity.getTransitions()
                .stream()
                .map(mapper::toDTO)
                .toList();
        dto.setTransitions(transitions);
        return dto;
    }
}
