package com.cycrilabs.vuestra.projects.core.workflows.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowStateDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.CreateWorkflowTransitionDTO;
import com.cycrilabs.vuestra.projects.api.workflows.entity.InvalidWorkflowException;

class WorkflowValidatorTest {
    private static CreateWorkflowStateDTO state(final String name) {
        final CreateWorkflowStateDTO state = new CreateWorkflowStateDTO();
        state.setName(name);
        return state;
    }

    private static CreateWorkflowTransitionDTO transition(final String from, final String to) {
        final CreateWorkflowTransitionDTO transition = new CreateWorkflowTransitionDTO();
        transition.setFromStateName(from);
        transition.setToStateName(to);
        return transition;
    }

    @Test
    void returnsTheNamesOfValidStates() {
        assertThat(WorkflowValidator.validateStates(List.of(state("Todo"), state("Done"))))
                .containsExactlyInAnyOrder("Todo", "Done");
    }

    @Test
    void acceptsASingleState() {
        assertThat(WorkflowValidator.validateStates(List.of(state("Todo"))))
                .containsExactly("Todo");
    }

    @Test
    void rejectsAWorkflowWithoutStates() {
        assertThatThrownBy(() -> WorkflowValidator.validateStates(List.of()))
                .isInstanceOf(InvalidWorkflowException.class)
                .hasMessage("A workflow requires at least one state.");
        assertThatThrownBy(() -> WorkflowValidator.validateStates(null))
                .isInstanceOf(InvalidWorkflowException.class)
                .hasMessage("A workflow requires at least one state.");
    }

    @Test
    void rejectsStatesWithTheSameName() {
        assertThatThrownBy(() -> WorkflowValidator.validateStates(
                List.of(state("Todo"), state("Done"), state("Todo"))))
                .isInstanceOf(InvalidWorkflowException.class)
                .hasMessage("Workflow state \"Todo\" is listed more than once.");
    }

    @Test
    void rejectsStatesWithoutName() {
        assertThatThrownBy(() -> WorkflowValidator.validateStates(List.of(state(" "))))
                .isInstanceOf(InvalidWorkflowException.class);
    }

    @Test
    void rejectsRemovingStatesWithIssuesByName() {
        assertThatCode(() -> WorkflowValidator.validateRemovedStates(List.of()))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> WorkflowValidator.validateRemovedStates(
                List.of("Doing", "Done")))
                .isInstanceOf(InvalidWorkflowException.class)
                .hasMessageContaining("cannot be removed or renamed: \"Doing\", \"Done\".");
    }

    @Test
    void rejectsTransitionsOfUnknownStates() {
        final Set<String> stateNames = Set.of("Todo", "Done");

        assertThatCode(() -> WorkflowValidator.validateTransitions(
                List.of(transition("Todo", "Done")), stateNames)).doesNotThrowAnyException();
        assertThatThrownBy(() -> WorkflowValidator.validateTransitions(
                List.of(transition("Todo", "Closed")), stateNames))
                .isInstanceOf(InvalidWorkflowException.class)
                .hasMessageContaining("Closed");
        assertThatThrownBy(() -> WorkflowValidator.validateTransitions(
                List.of(transition(null, "Done")), new HashSet<>(stateNames)))
                .isInstanceOf(InvalidWorkflowException.class);
    }
}
