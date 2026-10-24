package com.cycrilabs.vuestra.projects.core.sprints.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.workflows.entity.WorkflowStateCategory;
import com.cycrilabs.vuestra.projects.core.issues.entity.Issue;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

class SprintCompletionTest {
    private static Issue issue(final String title, final WorkflowStateCategory category,
            final Long estimation) {
        final Issue issue = new Issue();
        issue.setTitle(title);
        issue.setEstimation(estimation);
        if (category != null) {
            final WorkflowState state = new WorkflowState();
            state.setName(category.name());
            state.setCategory(category);
            issue.setWorkflowState(state);
        }
        return issue;
    }

    @Test
    void splitsDoneAndUnfinishedIssues() {
        final Issue done = issue("done", WorkflowStateCategory.DONE, 60L);
        final Issue inProgress = issue("in progress", WorkflowStateCategory.IN_PROGRESS, 30L);
        final Issue todo = issue("todo", WorkflowStateCategory.TODO, null);
        final Issue withoutState = issue("without state", null, 15L);

        final SprintCompletion completion =
                SprintCompletion.of(List.of(done, inProgress, todo, withoutState));

        assertThat(completion.doneIssues()).containsExactly(done);
        assertThat(completion.unfinishedIssues()).containsExactly(inProgress, todo, withoutState);
        assertThat(completion.doneEstimation()).isEqualTo(60L);
        assertThat(completion.unfinishedEstimation()).isEqualTo(45L);
    }

    @Test
    void ignoresDeletedIssues() {
        final Issue deleted = issue("deleted", WorkflowStateCategory.TODO, 30L);
        deleted.setDeleted(true);
        final Issue deletedDone = issue("deleted done", WorkflowStateCategory.DONE, 30L);
        deletedDone.setDeleted(true);

        final SprintCompletion completion = SprintCompletion.of(List.of(deleted, deletedDone));

        assertThat(completion.doneIssues()).isEmpty();
        assertThat(completion.unfinishedIssues()).isEmpty();
        assertThat(completion.doneEstimation()).isZero();
        assertThat(completion.unfinishedEstimation()).isZero();
    }
}
