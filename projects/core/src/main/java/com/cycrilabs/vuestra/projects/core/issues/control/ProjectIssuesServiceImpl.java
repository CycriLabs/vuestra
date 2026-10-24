package com.cycrilabs.vuestra.projects.core.issues.control;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.BadRequestException;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.boundary.ProjectIssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.InvalidIssueRankException;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.RankIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.boundary.MilestoneRepository;
import com.cycrilabs.vuestra.projects.core.milestones.entity.Milestone;
import com.cycrilabs.vuestra.projects.core.projects.boundary.ProjectsRepository;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.sprints.boundary.SprintsRepository;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class ProjectIssuesServiceImpl implements ProjectIssuesService {
    private final IssuesService issuesService;
    private final IssuesRepository repository;
    private final IssueMapper mapper;
    private final ProjectsRepository projectsRepository;
    private final MilestoneRepository milestoneRepository;
    private final SprintsRepository sprintsRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public IssueDTO create(@NotNull final String projectSlug, @NotNull final CreateIssueDTO issue)
            throws DataNotFoundException {
        final Issue entity = mapper.fromDTO(issue);
        final Project project = projectsRepository.findBySlug(projectSlug);
        validateProjectWorkflowAssigned(project);
        entity.setProject(project);
        setMilestoneFromId(entity, issue.getMilestoneId());
        setParentFromId(entity, issue.getParentId());
        setSprintFromId(entity, issue.getSprintId());
        if (issue.getWorkflowStateId() != null) {
            resolveWorkflowState(entity, issue.getWorkflowStateId(), project.getWorkflow());
        } else if (project.getWorkflow() != null) {
            entity.setWorkflowState(project.getWorkflow().resolveInitialState());
        }
        // new issues are appended to the end of the project's issues, e.g. of the backlog
        entity.setRank(IssueRanks.between(repository.findLastRank(project), null));
        repository.persistIssue(project, entity);
        return mapper.toDTO(entity);
    }

    private void validateProjectWorkflowAssigned(final Project project) {
        if (project == null || project.getWorkflow() == null) {
            throw new BadRequestException(
                    "Project has no workflow assigned yet. Assign a workflow before creating issues.");
        }
    }

    @Override
    public ListDTO<IssueDTO> read(@NotNull final String projectSlug,
            @NotNull final IssuesRequestDTO requestParams) {
        final List<IssueDTO> issues = repository.findByFilter(projectSlug, requestParams)
                .map(mapper::toDTO)
                .toList();
        final Long issuesCount = repository.countByFilter(projectSlug, requestParams);
        return new ListDTO<>(issues, issuesCount);
    }

    @Override
    public IssueDTO read(@NotNull final String projectSlug, @NotNull final String businessId)
            throws DataNotFoundException {
        final Issue issue = repository.findOne(projectSlug, businessId);
        return mapper.toDTO(issue);
    }

    @Override
    public void update(@NotNull final String projectSlug, @NotNull final String businessId,
            @NotNull final UpdateIssueDTO issue) throws DataNotFoundException {
        final Issue entity = repository.findOne(projectSlug, businessId);
        mapper.patchDTO(issue, entity);
        setMilestoneFromId(entity, issue.getMilestoneId());
        setParentFromId(entity, issue.getParentId());
        setSprintFromId(entity, issue.getSprintId());
        if (issue.getWorkflowStateId() != null && !isCurrentWorkflowState(entity,
                issue.getWorkflowStateId())) {
            validateAndResolveWorkflowStateTransition(entity, issue.getWorkflowStateId(),
                    entity.getProject().getWorkflow());
        }
    }

    /**
     * The request is checked before anything is written, so an invalid request does not need to
     * mark the transaction for rollback. Within the transaction of a calling process, the process
     * can then report it as validation error instead of failing to commit. In validate only mode,
     * the issue is not moved.
     */
    @Override
    @Transactional(dontRollbackOn = InvalidIssueRankException.class)
    public void rank(@NotNull final String projectSlug, @NotNull final String businessId,
            @NotNull final RankIssueDTO payload) throws DataNotFoundException {
        final Issue entity = repository.findOne(projectSlug, businessId);
        final boolean before = payload.getBefore() != null && !payload.getBefore().isBlank();
        final boolean after = payload.getAfter() != null && !payload.getAfter().isBlank();
        if (before == after) {
            throw new InvalidIssueRankException(
                    "Exactly one issue to rank the issue before or after is required.");
        }
        final String referenceId = before ? payload.getBefore() : payload.getAfter();
        if (referenceId.equals(businessId)) {
            throw new InvalidIssueRankException(MessageFormat.format(
                    "Issue \"{0}\" cannot be ranked relative to itself.", businessId));
        }
        final Issue reference;
        try {
            reference = repository.findOne(projectSlug, referenceId);
        } catch (final DataNotFoundException e) {
            throw new InvalidIssueRankException(e.getMessage());
        }
        if (requestExecutionContext.isValidateOnly()) {
            return;
        }

        final Project project = entity.getProject();
        entity.setRank(before
                ? IssueRanks.between(
                        repository.findRankBefore(project, reference.getRank(), entity),
                        reference.getRank())
                : IssueRanks.between(reference.getRank(),
                        repository.findRankAfter(project, reference.getRank(), entity)));
    }

    @Override
    public void delete(@NotNull final String projectSlug, @NotNull final String businessId)
            throws DataNotFoundException {
        repository.delete(projectSlug, businessId);
    }

    @Override
    public ListDTO<IssueDTO> readChildren(@NotNull final String projectSlug,
            @NotNull final String businessId,
            @NotNull final PageRequestDTO requestParams) throws DataNotFoundException {
        final Issue issue = repository.findOne(projectSlug, businessId);
        return issuesService.readChildren(issue.getId(), requestParams);
    }

    @Override
    public IssueDTO readParent(@NotNull final String projectSlug, @NotNull final String businessId)
            throws DataNotFoundException {
        final Issue issue = repository.findOne(projectSlug, businessId);
        if (issue.getParent() == null) {
            throw new DataNotFoundException(
                    MessageFormat.format("Issue \"{0}\" has no parent.", businessId));
        }
        return mapper.toDTO(issue.getParent());
    }

    private void setMilestoneFromId(final Issue entity, final String milestoneId)
            throws DataNotFoundException {
        if (milestoneId == null) {
            return;
        }

        if (milestoneId.isBlank()) {
            entity.setMilestone(null);
            return;
        }

        entity.setMilestone(resolveMilestone(entity, milestoneId));
    }

    private Milestone resolveMilestone(final Issue issue, final String milestoneId)
            throws DataNotFoundException {
        try {
            final UUID milestoneUuid = UUID.fromString(milestoneId);
            final Milestone milestone = milestoneRepository.findById(milestoneUuid);

            // Validate that the milestone belongs to the same project as the issue
            if (!milestone.getProject().getId().equals(issue.getProject().getId())) {
                throw new BadRequestException(
                        "Milestone does not belong to the same project as the issue");
            }

            return milestone;
        } catch (final IllegalArgumentException e) {
            throw new BadRequestException("Invalid milestone ID format: " + milestoneId);
        }
    }

    /**
     * Plans the issue in the sprint with the given ID: {@code null} keeps the sprint, blank moves
     * the issue into the backlog.
     */
    private void setSprintFromId(final Issue entity, final String sprintId) {
        if (sprintId == null) {
            return;
        }

        if (sprintId.isBlank()) {
            entity.setSprint(null);
            return;
        }

        entity.setSprint(resolveSprint(entity, sprintId));
    }

    /**
     * Resolves a sprint of the issue's project an issue can be planned in, i.e. one that is not
     * completed. An issue already planned in a completed sprint keeps it.
     */
    private Sprint resolveSprint(final Issue issue, final String sprintId) {
        final UUID sprintUuid;
        try {
            sprintUuid = UUID.fromString(sprintId);
        } catch (final IllegalArgumentException e) {
            throw new BadRequestException("Invalid sprint ID format: " + sprintId);
        }

        final Sprint sprint;
        try {
            sprint = sprintsRepository.findOne(issue.getProject(), sprintUuid);
        } catch (final DataNotFoundException e) {
            throw new BadRequestException(e.getMessage());
        }
        if (sprint.getState() == SprintState.COMPLETED && !sprintUuid.equals(issue.getSprintId())) {
            throw new BadRequestException(MessageFormat.format(
                    "Sprint \"{0}\" is completed, issues cannot be planned in it anymore.",
                    sprint.getName()));
        }
        return sprint;
    }

    private void resolveWorkflowState(final Issue entity, final UUID workflowStateId,
            final Workflow workflow) {
        if (workflow == null) {
            return;
        }

        workflow.getStates()
                .stream()
                .filter(state -> state.getId().equals(workflowStateId))
                .findFirst()
                .ifPresentOrElse(
                        entity::setWorkflowState,
                        () -> {
                            throw new BadRequestException(
                                    "Workflow state not found in the project's workflow: "
                                            + workflowStateId);
                        });
    }

    private boolean isCurrentWorkflowState(final Issue entity, final UUID workflowStateId) {
        return entity.getWorkflowState() != null
                && workflowStateId.equals(entity.getWorkflowState().getId());
    }

    private void validateAndResolveWorkflowStateTransition(final Issue entity,
            final UUID newWorkflowStateId, final Workflow workflow) {
        if (workflow == null) {
            return;
        }

        final WorkflowState newState = workflow.getStates()
                .stream()
                .filter(state -> state.getId().equals(newWorkflowStateId))
                .findFirst()
                .orElseThrow(() -> new BadRequestException(
                        "Workflow state not found in the project's workflow: '"
                                + newWorkflowStateId + "'"));

        final WorkflowState currentState = entity.getWorkflowState();
        if (currentState != null && !workflow.isTransitionValid(currentState, newState)) {
            throw new BadRequestException(MessageFormat.format(
                    "Invalid state transition from ''{0}'' to ''{1}''. "
                            + "No valid transition exists for this state change.",
                    currentState.getName(), newState.getName()));
        }

        entity.setWorkflowState(newState);
    }

    private void setParentFromId(final Issue entity, final String parentId)
            throws DataNotFoundException {
        if (parentId == null) {
            return;
        }

        if (parentId.isBlank()) {
            entity.setParent(null);
            return;
        }

        entity.setParent(resolveParent(entity, parentId));
    }

    private Issue resolveParent(final Issue issue, final String parentId)
            throws DataNotFoundException {
        try {
            final UUID parentUuid = UUID.fromString(parentId);
            final Issue parent = repository.findById(parentUuid);

            // Validate that the parent belongs to the same project as the issue
            if (!parent.getProject().getId().equals(issue.getProject().getId())) {
                throw new BadRequestException("Parent issue does not belong to the same project");
            }

            // Validate that setting this parent won't create a circular reference
            if (wouldCreateCircularReference(issue, parent)) {
                throw new BadRequestException(
                        "Setting this parent would create a circular reference");
            }

            return parent;
        } catch (final IllegalArgumentException e) {
            throw new BadRequestException("Invalid parent ID format: " + parentId);
        }
    }

    private boolean wouldCreateCircularReference(final Issue issue, final Issue parent) {
        // If issue has no ID yet (new issue), it can't create a circular reference
        if (issue.getId() == null) {
            return false;
        }

        // Check if the parent is the same as the issue itself
        if (parent.getId().equals(issue.getId())) {
            return true;
        }

        // Check if the parent has the issue in its parent chain
        // Use a maximum depth to prevent infinite loops in case of corrupted data
        final int maxDepth = 100;
        Issue currentParent = parent.getParent();
        int depth = 0;

        while (currentParent != null && depth < maxDepth) {
            if (currentParent.getId().equals(issue.getId())) {
                return true;
            }
            currentParent = currentParent.getParent();
            depth++;
        }

        // If we reached max depth, assume there might be a circular reference
        // This is a safety measure for corrupted data
        if (depth >= maxDepth) {
            throw new BadRequestException(
                    "Parent hierarchy too deep or contains circular reference");
        }

        return false;
    }
}
