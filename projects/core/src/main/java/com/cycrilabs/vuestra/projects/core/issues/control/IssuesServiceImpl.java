package com.cycrilabs.vuestra.projects.core.issues.control;

import java.text.MessageFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.projects.api.issues.boundary.IssuesService;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkDeleteIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssueFailureDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkIssuesResultDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.BulkUpdateIssuesDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.core.issues.boundary.IssuesRepository;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.milestones.boundary.MilestoneRepository;
import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class IssuesServiceImpl implements IssuesService {
    private final IssuesRepository repository;
    private final IssueMapper mapper;
    private final MilestoneRepository milestoneRepository;
    private final RequestExecutionContext requestExecutionContext;

    @Override
    public ListDTO<IssueDTO> read(@NotNull final IssuesRequestDTO requestParams,
            @NotNull final AccessContext context) {
        final List<IssueDTO> issues = repository.findByFilter(requestParams, context)
                .map(mapper::toDTO)
                .toList();
        final Long issuesCount = repository.countByFilter(requestParams, context);
        return new ListDTO<>(issues, issuesCount);
    }

    @Override
    public IssueDTO read(final UUID id) throws DataNotFoundException {
        final Issue issue = repository.findById(id);
        return mapper.toDTO(issue);
    }

    /**
     * Invalid changes are reported per issue instead of thrown, so they neither fail the other
     * issues nor mark the transaction of a calling process for rollback.
     */
    @Override
    public BulkIssuesResultDTO bulkUpdate(@NotNull final BulkUpdateIssuesDTO bulkUpdateRequest) {
        final BulkIssuesResultDTO result = new BulkIssuesResultDTO();
        final Set<UUID> ids = new LinkedHashSet<>(bulkUpdateRequest.getIssueIds());
        final Map<UUID, Issue> issues = findAllByIds(ids);
        for (final UUID id : ids) {
            final Issue issue = issues.get(id);
            if (issue == null) {
                result.getFailed().add(notFound(id));
                continue;
            }

            final WorkflowState workflowState;
            try {
                workflowState = resolveWorkflowState(issue, bulkUpdateRequest.getWorkflowStateId());
            } catch (final InvalidWorkflowStateException e) {
                result.getFailed()
                        .add(new BulkIssueFailureDTO(id, issue.getBusinessId(), e.getMessage()));
                continue;
            }

            if (!requestExecutionContext.isValidateOnly()) {
                if (workflowState != null) {
                    issue.setWorkflowState(workflowState);
                }
                if (bulkUpdateRequest.getAssignee() != null) {
                    issue.setAssignee(bulkUpdateRequest.getAssignee().isBlank()
                            ? null
                            : bulkUpdateRequest.getAssignee());
                }
            }
            result.getSucceeded().add(id);
        }
        return result;
    }

    @Override
    public BulkIssuesResultDTO bulkDelete(@NotNull final BulkDeleteIssuesDTO bulkDeleteRequest) {
        final BulkIssuesResultDTO result = new BulkIssuesResultDTO();
        final Set<UUID> ids = new LinkedHashSet<>(bulkDeleteRequest.getIssueIds());
        final Map<UUID, Issue> issues = findAllByIds(ids);
        for (final UUID id : ids) {
            final Issue issue = issues.get(id);
            if (issue == null) {
                result.getFailed().add(notFound(id));
                continue;
            }

            if (!requestExecutionContext.isValidateOnly()) {
                issue.setDeleted(true);
            }
            result.getSucceeded().add(id);
        }
        return result;
    }

    private Map<UUID, Issue> findAllByIds(final Set<UUID> ids) {
        return repository.findAllByIds(ids)
                .stream()
                .collect(Collectors.toMap(Issue::getId, Function.identity()));
    }

    private static BulkIssueFailureDTO notFound(final UUID id) {
        return new BulkIssueFailureDTO(id, null,
                MessageFormat.format("Issue with ID \"{0}\" not found.", id));
    }

    /**
     * Resolves the state the issue is moved to, {@code null} if it keeps its state.
     *
     * @throws InvalidWorkflowStateException if the issue cannot be moved to the state
     */
    private static WorkflowState resolveWorkflowState(final Issue issue,
            final UUID workflowStateId) {
        if (workflowStateId == null) {
            return null;
        }

        final Workflow workflow = issue.getProject().getWorkflow();
        if (workflow == null) {
            throw new InvalidWorkflowStateException(MessageFormat.format(
                    "Project \"{0}\" has no workflow assigned.", issue.getProject().getTitle()));
        }
        return IssueWorkflowStates.resolveTransition(issue.getWorkflowState(), workflowStateId,
                workflow);
    }

    @Override
    public ListDTO<IssueDTO> readChildren(final UUID id,
            @NotNull final PageRequestDTO requestParams) throws DataNotFoundException {
        // Verify parent issue exists
        repository.findById(id);

        final IssuesRequestDTO updatedRequestParams = IssuesRequestDTO.builder()
                .top(requestParams.getTop())
                .skip(requestParams.getSkip())
                .sort(requestParams.getSort())
                .parents(Set.of(id))
                .build();
        // children belong to the parent's project, whose access the caller checks
        final List<IssueDTO> childIssues =
                repository.findByFilter(updatedRequestParams, AccessContext.system())
                        .map(mapper::toDTO)
                        .toList();
        final Long childIssuesCount =
                repository.countByFilter(updatedRequestParams, AccessContext.system());
        return new ListDTO<>(childIssues, childIssuesCount);
    }
}
