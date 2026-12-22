package com.cycrilabs.vuestra.projects.core.projects.control;

import java.util.List;
import java.util.Objects;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessEvaluator;
import com.cycrilabs.vuestra.acl.ext.control.AccessGuard;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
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
        applyAccess(entity, project);
        repository.persistProject(entity);
        return toDTO(entity, AccessContext.system());
    }

    @Override
    public ListDTO<ProjectDTO> read(@NotNull final ProjectsRequestDTO requestParams,
            @NotNull final AccessContext context) {
        final List<ProjectDTO> projects =
                repository.findByFilter(requestParams, context)
                        .stream()
                        .map(project -> toDTO(project, context))
                        .toList();
        final Long projectsCount = repository.countByFilter(requestParams, context);
        return new ListDTO<>(projects, projectsCount);
    }

    @Override
    public ProjectDTO read(@NotNull final String slug, @NotNull final AccessContext context)
            throws DataNotFoundException {
        final Project project = repository.findBySlug(slug);
        final Permission permission = AccessGuard.require(project, project.getAclEntries(),
                context, Permission.READ, "Project", slug);
        final ProjectDTO dto = mapper.toDTO(project);
        dto.setMyPermission(permission);
        return dto;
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
                    .forEach(board -> board.migrateStates(workflow));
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
     * Set owner, visibility and entries of a new project from the DTO, as the orchestrator
     * prepared them.
     */
    static void applyAccess(final Project entity, final CreateProjectDTO project) {
        if (project.getOwnerType() != null && project.getOwnerId() != null) {
            entity.setOwnership(new Ownership(
                    new Principal(project.getOwnerType(), project.getOwnerId())));
        }
        entity.setVisibility(Objects.requireNonNullElse(project.getVisibility(),
                Visibility.PRIVATE));
        project.getEntries().stream()
                .map(GrantDTO::toGrant)
                .forEach(entity::addAclEntry);
    }

    private ProjectDTO toDTO(final Project project, final AccessContext context) {
        final ProjectDTO dto = mapper.toDTO(project);
        dto.setMyPermission(AccessEvaluator.effective(project, project.getAclEntries(), context)
                .orElse(null));
        return dto;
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
