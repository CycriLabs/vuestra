package com.cycrilabs.vuestra.projects.core.issues.control;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.projects.core.workflows.entity.Workflow;
import com.cycrilabs.vuestra.projects.core.workflows.entity.WorkflowState;

/**
 * Rules for moving an issue to another state of its project's workflow.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class IssueWorkflowStates {
    /**
     * Resolves the state of the workflow an issue in the current state is moved to.
     *
     * @param currentState the issue's state, {@code null} if it has none yet
     * @throws InvalidWorkflowStateException if the state is not part of the workflow or no transition leads
     *         from the current state to it
     */
    @NotNull
    static WorkflowState resolveTransition(final WorkflowState currentState,
            @NotNull final UUID newStateId, @NotNull final Workflow workflow) {
        final WorkflowState newState = workflow.getStates()
                .stream()
                .filter(state -> state.getId().equals(newStateId))
                .findFirst()
                .orElseThrow(() -> new InvalidWorkflowStateException(
                        "Workflow state not found in the project's workflow: '" + newStateId
                                + "'"));

        if (currentState != null && !currentState.equals(newState)
                && !workflow.isTransitionValid(currentState, newState)) {
            throw new InvalidWorkflowStateException(MessageFormat.format(
                    "Invalid state transition from ''{0}'' to ''{1}''. "
                            + "No valid transition exists for this state change.",
                    currentState.getName(), newState.getName()));
        }
        return newState;
    }
}
