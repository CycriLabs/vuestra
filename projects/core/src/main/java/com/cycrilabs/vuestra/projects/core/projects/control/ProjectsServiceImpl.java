package com.cycrilabs.vuestra.projects.core.projects.control;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.projects.boundary.ProjectsService;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.UpdateProjectDTO;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.kanban.boundary.KanbanBoardsRepository;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.workflows.boundary.WorkflowsRepository;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ProjectsServiceImpl implements ProjectsService {
    private final ProjectsRepository repository;
    private final WorkflowsRepository workflowsRepository;
    private final KanbanBoardsRepository kanbanBoardsRepository;
    private final ProjectMapper mapper;

    @Override
    public ProjectDTO create(@NotNull final CreateProjectDTO project)
            throws DuplicateEntityKeyException, DataNotFoundException {
        final Project entity = mapper.fromDTO(project);
        if (project.getWorkflowId() != null) {
            final Workflow workflow = workflowsRepository.findById(project.getWorkflowId());
            entity.setWorkflow(workflow);
        }
        repository.persistProject(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<ProjectDTO> read(@NotNull final ProjectsRequestDTO requestParams) {
        final List<ProjectDTO> projects =
                repository.findByFilter(requestParams)
                        .stream()
                        .map(mapper::toDTO)
                        .toList();
        final Long projectsCount = repository.countByFilter(requestParams);
        return new ListDTO<>(projects, projectsCount);
    }

    @Override
    public ProjectDTO read(@NotNull final String slug) throws DataNotFoundException {
        final Project project = repository.findBySlug(slug);
        return mapper.toDTO(project);
    }

    @Override
    public void update(@NotNull final String slug, @NotNull final UpdateProjectDTO project)
            throws DataNotFoundException {
        final Project entity = repository.findBySlug(slug);
        if (project.getWorkflowId() != null && !project.getWorkflowId()
                .equals(entity.getWorkflowId())) {
            final Workflow workflow = workflowsRepository.findById(project.getWorkflowId());
            entity.setWorkflow(workflow);
            migrateIssueStates(entity, workflow);
            kanbanBoardsRepository.findAllByProject(entity)
                    .forEach(board -> board.migrateVisibleStates(workflow));
        }
        mapper.patchDTO(project, entity);
    }

    @Override
    public void delete(@NotNull final String slug) throws DataNotFoundException {
        final Project entity = repository.findBySlug(slug);
        repository.softDeleteProjectIssues(entity);
        entity.setDeleted(true);
    }

    @Override
    public ListDTO<String> getProjectAssignees(final String slug,
            final PageRequestDTO requestParams) throws DataNotFoundException {
        final Project entity = repository.findBySlug(slug);
        final List<String> entities = repository.findProjectAssignees(entity, requestParams);
        final Long count = repository.countProjectAssignees(entity);
        return new ListDTO<>(entities, count);
    }

    /**
     * Moves the issues of the project into the states of the given workflow. An issue is moved
     * into the state with the same name if the workflow has one, otherwise into the workflow's
     * initial state.
     */
    private void migrateIssueStates(final Project entity, final Workflow workflow) {
        final WorkflowState initialState = workflow.resolveInitialState();
        for (final Issue issue : entity.getIssues()) {
            final WorkflowState currentState = issue.getWorkflowState();
            final WorkflowState newState = currentState == null
                    ? null
                    : workflow.findStateByName(currentState.getName());
            issue.setWorkflowState(newState != null ? newState : initialState);
        }
    }
}
