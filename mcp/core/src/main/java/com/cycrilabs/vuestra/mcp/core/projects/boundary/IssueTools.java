package com.cycrilabs.vuestra.mcp.core.projects.boundary;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestMetadataDTO;
import com.cycrilabs.vuestra.mcp.core.infrastructure.Dates;
import com.cycrilabs.vuestra.mcp.core.infrastructure.McpTools;
import com.cycrilabs.vuestra.mcp.core.infrastructure.Names;
import com.cycrilabs.vuestra.mcp.core.projects.control.IssueViews;
import com.cycrilabs.vuestra.mcp.core.projects.control.PersonLookups;
import com.cycrilabs.vuestra.mcp.core.projects.control.ProjectLookups;
import com.cycrilabs.vuestra.mcp.core.projects.entity.IssueView;
import com.cycrilabs.vuestra.mcp.core.projects.entity.IssuesView;
import com.cycrilabs.vuestra.orchestrator.api.business.command.projects.boundary.ProjectIssuesCommandService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.IssuesQueryService;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectIssuesQueryService;
import com.cycrilabs.vuestra.projects.api.issues.entity.CreateIssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuePriority;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueType;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssuesRequestDTO;
import com.cycrilabs.vuestra.projects.api.issues.entity.UpdateIssueDTO;
import com.cycrilabs.vuestra.projects.api.milestones.entity.MilestoneDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowTransitionDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;
import io.quarkiverse.mcp.server.ToolCallException;

@McpTools
@RequiredArgsConstructor
@ApplicationScoped
public class IssueTools {
    private static final String NONE = "none";
    private static final int MAX_LIMIT = 100;

    private final IssuesQueryService issuesQueryService;
    private final ProjectIssuesQueryService projectIssuesQueryService;
    private final ProjectIssuesCommandService projectIssuesCommandService;
    private final ProjectLookups projectLookups;
    private final PersonLookups personLookups;
    private final IssueViews issueViews;

    @Tool(
            name = "search_issues",
            description = """
                    Searches issues, newest first, in one project or in all projects. All \
                    filters are optional and combined.""",
            annotations = @Tool.Annotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false)
    )
    public IssuesView searchIssues(
            @ToolArg(description = "Slug of the project; all projects if omitted",
                    required = false) final String project,
            @ToolArg(description = "Text the title or the issue ID contains, case ignored",
                    required = false) final String text,
            @ToolArg(description = "Status names of the project, see get_project; needs project",
                    required = false) final List<String> statuses,
            @ToolArg(description = "Status categories, e.g. TODO and IN_PROGRESS for open issues",
                    required = false) final List<WorkflowStateCategory> statusCategories,
            @ToolArg(description = "Issue types", required = false) final List<IssueType> types,
            @ToolArg(description = "Priorities", required = false)
            final List<IssuePriority> priorities,
            @ToolArg(description = "Name or email of the assignee, or 'me' for the user",
                    required = false) final String assignee,
            @ToolArg(description = "Maximum number of issues to return, at most 100",
                    defaultValue = "20") final int limit) throws DataNotFoundException {
        final IssuesRequestDTO request = IssuesRequestDTO.builder()
                .top(Math.clamp(limit, 1, MAX_LIMIT))
                .search(isBlank(text) ? null : text.strip())
                .categories(isEmpty(statusCategories) ? null : Set.copyOf(statusCategories))
                .types(isEmpty(types) ? null : Set.copyOf(types))
                .priorities(isEmpty(priorities) ? null : Set.copyOf(priorities))
                .assignees(isBlank(assignee) ? null : Set.of(personLookups.resolve(assignee)))
                .build();
        final ListDTO<IssueDTO> issues;
        if (!isBlank(project)) {
            final ProjectDTO dto = projectLookups.project(project);
            if (!isEmpty(statuses)) {
                final List<WorkflowStateDTO> states = projectLookups.states(dto);
                request.setWorkflowStates(statuses.stream()
                        .map(status -> Names.resolve("status", status, states,
                                WorkflowStateDTO::getName).getId())
                        .collect(Collectors.toSet()));
            }
            issues = projectIssuesQueryService.read(dto.getSlug(), request);
        } else {
            if (!isEmpty(statuses)) {
                throw new ToolCallException("Statuses differ between projects: pass a project, "
                        + "or use statusCategories.");
            }
            issues = issuesQueryService.read(request);
        }
        final Function<String, String> names = personLookups.names();
        return new IssuesView(issues.getData().stream()
                .map(issue -> issueViews.summary(issue, names))
                .toList(), issues.getMeta().getTotalCount());
    }

    @Tool(
            name = "get_issue",
            description = "Gets an issue with its description and all details.",
            annotations = @Tool.Annotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false)
    )
    public IssueView getIssue(
            @ToolArg(description = "Slug of the project") final String project,
            @ToolArg(description = "ID of the issue, e.g. WEB-12") final String issue)
            throws DataNotFoundException {
        return details(project, issue.strip());
    }

    @Tool(
            name = "create_issue",
            description = """
                    Creates an issue in a project as the user. The issue ID is generated; the \
                    issue starts in the first status of the project's workflow. Returns the \
                    created issue.""",
            annotations = @Tool.Annotations(readOnlyHint = false, destructiveHint = false,
                    idempotentHint = false, openWorldHint = false)
    )
    public IssueView createIssue(
            @ToolArg(description = "Slug of the project") final String project,
            @ToolArg(description = "Title of the issue") final String title,
            @ToolArg(description = "Type of the issue") final IssueType type,
            @ToolArg(description = "Priority of the issue; NORMAL if omitted", required = false)
            final IssuePriority priority,
            @ToolArg(description = "Description of the issue, Markdown", required = false)
            final String description,
            @ToolArg(description = "Due date, ISO date like 2026-12-31", required = false)
            final String dueDate,
            @ToolArg(description = "Estimated effort in minutes", required = false)
            final Long estimationMinutes) throws DataNotFoundException {
        final ProjectDTO dto = projectLookups.project(project);
        final CreateIssueDTO issue = new CreateIssueDTO();
        issue.setTitle(title);
        issue.setType(type);
        issue.setPriority(priority == null ? IssuePriority.NORMAL : priority);
        issue.setDescription(description);
        issue.setDueDate(Dates.parse("due date", dueDate));
        issue.setEstimation(estimationMinutes);
        final IssueDTO created =
                projectIssuesCommandService.create(dto.getSlug(), request(issue)).getData();
        return details(dto.getSlug(), created.getBusinessId());
    }

    @Tool(
            name = "update_issue",
            description = """
                    Changes an issue as the user. Only the given fields change. Status and \
                    milestone take the names listed by get_project; a status change must be a \
                    transition the project's workflow allows. Returns the changed issue.""",
            annotations = @Tool.Annotations(readOnlyHint = false, destructiveHint = true,
                    idempotentHint = true, openWorldHint = false)
    )
    public IssueView updateIssue(
            @ToolArg(description = "Slug of the project") final String project,
            @ToolArg(description = "ID of the issue, e.g. WEB-12") final String issue,
            @ToolArg(description = "New title", required = false) final String title,
            @ToolArg(description = "New description, Markdown", required = false)
            final String description,
            @ToolArg(description = "New type", required = false) final IssueType type,
            @ToolArg(description = "New priority", required = false)
            final IssuePriority priority,
            @ToolArg(description = "Name of the new status", required = false)
            final String status,
            @ToolArg(description = "Name or email of the new assignee, 'me' for the user, "
                    + "'none' to unassign", required = false) final String assignee,
            @ToolArg(description = "Version of the new milestone, 'none' to remove it",
                    required = false) final String milestone,
            @ToolArg(description = "New due date, ISO date like 2026-12-31", required = false)
            final String dueDate) throws DataNotFoundException {
        final ProjectDTO dto = projectLookups.project(project);
        final UpdateIssueDTO update = new UpdateIssueDTO();
        update.setTitle(blankToNull(title));
        update.setDescription(description);
        update.setType(type);
        update.setPriority(priority);
        update.setDueDate(Dates.parse("due date", dueDate));
        if (!isBlank(status)) {
            update.setWorkflowStateId(statusId(dto, issue.strip(), status));
        }
        if (!isBlank(assignee)) {
            update.setAssignee(isNone(assignee) ? "" : personLookups.resolve(assignee));
        }
        if (!isBlank(milestone)) {
            update.setMilestoneId(isNone(milestone) ? "" : milestoneId(dto, milestone));
        }
        if (isUnchanged(update)) {
            throw new ToolCallException("Nothing to change: pass at least one field.");
        }
        projectIssuesCommandService.update(dto.getSlug(), issue.strip(), request(update));
        return details(dto.getSlug(), issue.strip());
    }

    /**
     * Resolves the new status and checks the transition before the update: the update process
     * cannot report an invalid transition as validation error yet.
     */
    private UUID statusId(final ProjectDTO project, final String businessId, final String status)
            throws DataNotFoundException {
        final List<WorkflowStateDTO> states = projectLookups.states(project);
        final WorkflowStateDTO target =
                Names.resolve("status", status, states, WorkflowStateDTO::getName);
        final WorkflowStateDTO current =
                projectIssuesQueryService.read(project.getSlug(), businessId).getWorkflowState();
        if (current == null || current.getId().equals(target.getId())) {
            return target.getId();
        }
        final List<String> allowed = projectLookups.transitions(project, current.getId()).stream()
                .map(WorkflowTransitionDTO::getToStateId)
                .toList();
        if (!allowed.contains(target.getId().toString())) {
            throw new ToolCallException(String.format(
                    "The workflow does not allow changing the status from '%s' to '%s'. "
                            + "Allowed next statuses: %s", current.getName(), target.getName(),
                    allowed.isEmpty() ? "none" : states.stream()
                            .filter(state -> allowed.contains(state.getId().toString()))
                            .map(WorkflowStateDTO::getName)
                            .collect(Collectors.joining(", "))));
        }
        return target.getId();
    }

    private String milestoneId(final ProjectDTO project, final String milestone) {
        return Names.resolve("milestone", milestone, projectLookups.milestones(project.getSlug()),
                MilestoneDTO::getVersion).getId();
    }

    private IssueView details(final String project, final String businessId)
            throws DataNotFoundException {
        final IssueDTO issue = projectIssuesQueryService.read(project, businessId);
        return issueViews.details(issue, personLookups.names(), sprintName(project, issue));
    }

    private String sprintName(final String project, final IssueDTO issue)
            throws DataNotFoundException {
        if (issue.getSprintId() == null) {
            return null;
        }
        final UUID sprintId = issue.getSprintId();
        return projectLookups.sprints(project).stream()
                .filter(sprint -> sprintId.equals(sprint.getId()))
                .map(SprintDTO::getName)
                .findFirst()
                .orElse(null);
    }

    private static <T> ProcessRequestDTO<T> request(final T data) {
        final ProcessRequestDTO<T> request = new ProcessRequestDTO<>();
        request.setData(data);
        request.setMetadata(new ProcessRequestMetadataDTO());
        return request;
    }

    private static boolean isUnchanged(final UpdateIssueDTO update) {
        return update.getTitle() == null && update.getDescription() == null
                && update.getType() == null && update.getPriority() == null
                && update.getDueDate() == null && update.getWorkflowStateId() == null
                && update.getAssignee() == null && update.getMilestoneId() == null;
    }

    private static boolean isEmpty(final List<?> values) {
        return values == null || values.isEmpty();
    }

    private static boolean isNone(final String value) {
        return NONE.equalsIgnoreCase(value.strip());
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }

    private static String blankToNull(final String value) {
        return isBlank(value) ? null : value;
    }
}
