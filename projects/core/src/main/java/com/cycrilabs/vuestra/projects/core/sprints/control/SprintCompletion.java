package com.cycrilabs.vuestra.projects.core.sprints.control;

import java.util.Collection;
import java.util.List;

import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;

/**
 * The issues of a sprint to complete, split into done issues, i.e. those in a workflow state of
 * the {@link WorkflowStateCategory#DONE} category, which stay in the sprint, and unfinished
 * issues, which are moved out of the sprint. Deleted issues are ignored.
 *
 * @param doneIssues       the done issues
 * @param unfinishedIssues the unfinished issues
 */
public record SprintCompletion(List<Issue> doneIssues, List<Issue> unfinishedIssues) {
    /**
     * Splits the given issues of a sprint.
     *
     * @param issues the issues of the sprint
     * @return the done and unfinished issues
     */
    public static SprintCompletion of(final Collection<Issue> issues) {
        final List<Issue> openIssues = issues.stream()
                .filter(issue -> !issue.isDeleted())
                .toList();
        return new SprintCompletion(
                openIssues.stream().filter(SprintCompletion::isDone).toList(),
                openIssues.stream().filter(issue -> !isDone(issue)).toList());
    }

    /**
     * Whether the issue is done, i.e. in a workflow state of the done category.
     */
    public static boolean isDone(final Issue issue) {
        return issue.getWorkflowState() != null
                && issue.getWorkflowState().getCategory() == WorkflowStateCategory.DONE;
    }

    /**
     * Sum of the estimations of the done issues in minutes; issues without estimation count 0.
     */
    public long doneEstimation() {
        return estimation(doneIssues);
    }

    /**
     * Sum of the estimations of the unfinished issues in minutes; issues without estimation
     * count 0.
     */
    public long unfinishedEstimation() {
        return estimation(unfinishedIssues);
    }

    private static long estimation(final List<Issue> issues) {
        return issues.stream()
                .map(Issue::getEstimation)
                .filter(estimation -> estimation != null)
                .mapToLong(Long::longValue)
                .sum();
    }
}
