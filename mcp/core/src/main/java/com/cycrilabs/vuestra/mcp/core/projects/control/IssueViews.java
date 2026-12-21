package com.cycrilabs.vuestra.mcp.core.projects.control;

import java.util.function.Function;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.mcp.core.infrastructure.UiLinks;
import com.cycrilabs.vuestra.mcp.core.projects.entity.IssueSummaryView;
import com.cycrilabs.vuestra.mcp.core.projects.entity.IssueView;
import com.cycrilabs.vuestra.projects.api.issues.entity.IssueDTO;

/**
 * Maps issues to the views the issue tools return.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class IssueViews {
    private final UiLinks uiLinks;

    public IssueSummaryView summary(final IssueDTO issue,
            final Function<String, String> personNames) {
        final String slug = slug(issue);
        return new IssueSummaryView(issue.getBusinessId(), slug, issue.getTitle(),
                name(issue.getType()), name(issue.getPriority()), status(issue),
                statusCategory(issue), personNames.apply(issue.getAssignee()),
                uiLinks.issue(slug, issue.getBusinessId()));
    }

    /**
     * @param sprint the name of the sprint of the issue, if any
     */
    public IssueView details(final IssueDTO issue, final Function<String, String> personNames,
            final String sprint) {
        final String slug = slug(issue);
        return new IssueView(issue.getBusinessId(), slug, issue.getTitle(),
                issue.getDescription(), name(issue.getType()), name(issue.getPriority()),
                status(issue), statusCategory(issue), personNames.apply(issue.getAssignee()),
                issue.getMilestone() == null ? null : issue.getMilestone().getVersion(), sprint,
                issue.getStartDate(), issue.getDueDate(), issue.getEstimation(),
                issue.getCreated(), issue.getUpdated(), uiLinks.issue(slug, issue.getBusinessId()));
    }

    private static String slug(final IssueDTO issue) {
        return issue.getProject() == null ? null : issue.getProject().getSlug();
    }

    private static String status(final IssueDTO issue) {
        return issue.getWorkflowState() == null ? null : issue.getWorkflowState().getName();
    }

    private static String statusCategory(final IssueDTO issue) {
        return issue.getWorkflowState() == null ? null
                                                : name(issue.getWorkflowState().getCategory());
    }

    private static String name(final Enum<?> value) {
        return value == null ? null : value.name();
    }
}
