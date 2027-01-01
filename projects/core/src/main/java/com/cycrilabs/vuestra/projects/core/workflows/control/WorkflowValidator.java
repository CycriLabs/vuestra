package com.cycrilabs.vuestra.projects.core.workflows.control;

import java.text.MessageFormat;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.InvalidWorkflowException;

/**
 * Validates the rules of workflows. The checks work on data loaded by the caller and do not
 * access the database. The rules are:
 * <ul>
 *     <li>a workflow has at least one state, as issues need an initial state,</li>
 *     <li>each state has a name that is unique within the workflow,</li>
 *     <li>transitions connect states of the workflow,</li>
 *     <li>states that issues refer to are not removed; deleted issues do not count.</li>
 * </ul>
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class WorkflowValidator {
    /**
     * Validates that a workflow has states and that their names are valid.
     *
     * @param states the states, {@code null} counts as none
     * @return the names of the states
     * @throws InvalidWorkflowException if there is no state, or a name is missing or used more
     *         than once
     */
    static Set<String> validateStates(final List<CreateWorkflowStateDTO> states) {
        if (states == null || states.isEmpty()) {
            throw new InvalidWorkflowException("A workflow requires at least one state.");
        }

        final Set<String> names = new HashSet<>();
        for (final CreateWorkflowStateDTO state : states) {
            if (state == null || state.getName() == null || state.getName().isBlank()) {
                throw new InvalidWorkflowException("Workflow states require a name.");
            }
            if (!names.add(state.getName())) {
                throw new InvalidWorkflowException(MessageFormat.format(
                        "Workflow state \"{0}\" is listed more than once.", state.getName()));
            }
        }
        return names;
    }

    /**
     * Validates that the transitions connect states of the workflow.
     *
     * @param transitions the transitions
     * @param stateNames the names of the states of the workflow
     * @throws InvalidWorkflowException if a transition refers to another state
     */
    static void validateTransitions(final List<CreateWorkflowTransitionDTO> transitions,
            final Collection<String> stateNames) {
        for (final CreateWorkflowTransitionDTO transition : transitions) {
            if (!stateNames.contains(transition.getFromStateName())
                    || !stateNames.contains(transition.getToStateName())) {
                throw new InvalidWorkflowException(MessageFormat.format(
                        "Invalid state name in transition. FromState is \"{0}\", toState is "
                                + "\"{1}\".",
                        transition.getFromStateName(), transition.getToStateName()));
            }
        }
    }

    /**
     * Validates that no issue, except deleted ones, refers to a state that is removed from its
     * workflow. The message names only the states, as the caller may not have access to the
     * projects of the issues.
     *
     * @param usedStateNames the names of the removed states that issues refer to
     * @throws InvalidWorkflowException if there is such a state
     */
    static void validateRemovedStates(final List<String> usedStateNames) {
        if (!usedStateNames.isEmpty()) {
            throw new InvalidWorkflowException(MessageFormat.format(
                    "Workflow states that still have issues cannot be removed or renamed: {0}. "
                            + "Move the issues to other states first.",
                    usedStateNames.stream()
                            .map(name -> '"' + name + '"')
                            .collect(Collectors.joining(", "))));
        }
    }
}
