package com.cycrilabs.vuestra.projects.core.sprints.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.sprints.boundary.ProjectSprintsService;
import com.cycrilabs.vuestra.projects.api.sprints.entity.CreateSprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.InvalidSprintException;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintsRequestDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.UpdateSprintDTO;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.sprints.boundary.SprintsRepository;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ProjectSprintsServiceImpl implements ProjectSprintsService {
    private final SprintsRepository repository;
    private final SprintMapper mapper;
    private final ProjectsRepository projectsRepository;
    private final IssuesRepository issuesRepository;
    private final RequestExecutionContext requestExecutionContext;

    /**
     * The rules are checked before anything is written, so a violated rule does not need to mark
     * the transaction for rollback. Within the transaction of a calling process, the process can
     * then report the violation as validation error instead of failing to commit.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidSprintException.class)
    public SprintDTO create(@NotNull final String projectSlug,
            @NotNull final CreateSprintDTO payload) throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        SprintValidator.validateScrumEnabled(project);
        SprintValidator.validateName(payload.getName());
        SprintValidator.validateDates(payload.getStartDate(), payload.getEndDate());

        final Sprint entity = mapper.fromDTO(payload);
        entity.setProject(project);
        entity.setProjectId(project.getId());
        repository.persistSprint(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<SprintDTO> read(@NotNull final String projectSlug,
            @NotNull final SprintsRequestDTO requestParams) throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        final List<SprintDTO> sprints = repository.findByFilter(project, requestParams)
                .stream()
                .map(mapper::toDTO)
                .toList();
        final Long sprintsCount = repository.countByFilter(project, requestParams);
        return new ListDTO<>(sprints, sprintsCount);
    }

    @Override
    public SprintDTO read(@NotNull final String projectSlug, @NotNull final UUID sprintId)
            throws DataNotFoundException {
        return mapper.toDTO(findSprint(projectSlug, sprintId));
    }

    /**
     * In validate only mode, the changes are checked but not applied. The rules are checked before
     * anything is written, see {@link #create}.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidSprintException.class)
    public void update(@NotNull final String projectSlug, @NotNull final UUID sprintId,
            @NotNull final UpdateSprintDTO payload) throws DataNotFoundException {
        final Sprint entity = findSprint(projectSlug, sprintId);
        SprintValidator.validateNotCompleted(entity);
        SprintValidator.validateName(payload.getName());
        SprintValidator.validateDates(
                payload.getStartDate() != null ? payload.getStartDate() : entity.getStartDate(),
                payload.getEndDate() != null ? payload.getEndDate() : entity.getEndDate());
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        mapper.patchEntity(payload, entity);
    }

    /**
     * Only planned sprints can be deleted, see {@link #create} for the transaction. The issues of
     * the sprint are moved into the backlog.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidSprintException.class)
    public void delete(@NotNull final String projectSlug, @NotNull final UUID sprintId)
            throws DataNotFoundException {
        final Sprint entity = findSprint(projectSlug, sprintId);
        SprintValidator.validateDeletable(entity);
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        for (final Issue issue : issuesRepository.findAllBySprint(entity.getId())) {
            issue.setSprint(null);
        }
        repository.deleteSprint(entity);
    }

    private Sprint findSprint(final String projectSlug, final UUID sprintId)
            throws DataNotFoundException {
        final Project project = projectsRepository.findBySlug(projectSlug);
        return repository.findOne(project, sprintId);
    }
}
