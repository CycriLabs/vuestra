package com.cycrilabs.vuestra.projects.core.issues.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowTransition;

class IssueWorkflowStatesTest {
    private final Workflow workflow = new Workflow();
    private final WorkflowState open = state("Open");
    private final WorkflowState inProgress = state("In progress");
    private final WorkflowState done = state("Done");

    IssueWorkflowStatesTest() {
        workflow.addState(open);
        workflow.addState(inProgress);
        workflow.addState(done);
        final WorkflowTransition start = new WorkflowTransition();
        start.setFromState(open);
        start.setToState(inProgress);
        workflow.addTransition(start);
    }

    @Test
    void resolvesAStateReachableByATransition() {
        assertThat(IssueWorkflowStates.resolveTransition(open, inProgress.getId(), workflow))
                .isSameAs(inProgress);
    }

    @Test
    void resolvesAnyStateForAnIssueWithoutState() {
        assertThat(IssueWorkflowStates.resolveTransition(null, done.getId(), workflow))
                .isSameAs(done);
    }

    @Test
    void keepsTheCurrentState() {
        assertThat(IssueWorkflowStates.resolveTransition(done, done.getId(), workflow))
                .isSameAs(done);
    }

    @Test
    void rejectsAStateWithoutTransition() {
        assertThatThrownBy(
                () -> IssueWorkflowStates.resolveTransition(open, done.getId(), workflow))
                .isInstanceOf(InvalidWorkflowStateException.class)
                .hasMessage("Invalid state transition from 'Open' to 'Done'. "
                        + "No valid transition exists for this state change.");
    }

    @Test
    void rejectsAStateOfAnotherWorkflow() {
        final UUID otherState = UUID.randomUUID();

        assertThatThrownBy(
                () -> IssueWorkflowStates.resolveTransition(open, otherState, workflow))
                .isInstanceOf(InvalidWorkflowStateException.class)
                .hasMessage("Workflow state not found in the project's workflow: '" + otherState
                        + "'");
    }

    private static WorkflowState state(final String name) {
        final WorkflowState state = new WorkflowState();
        state.setId(UUID.randomUUID());
        state.setName(name);
        return state;
    }
}
