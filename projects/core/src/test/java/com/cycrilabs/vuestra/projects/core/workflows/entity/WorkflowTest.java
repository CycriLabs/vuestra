package com.cycrilabs.vuestra.projects.core.workflows.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class WorkflowTest {
    private final Workflow workflow = new Workflow();
    private final WorkflowState todo = addState("Todo");
    private final WorkflowState doing = addState("Doing");
    private final WorkflowState done = addState("Done");

    private WorkflowState addState(final String name) {
        final WorkflowState state = new WorkflowState();
        state.setId(UUID.randomUUID());
        state.setName(name);
        workflow.addState(state);
        return state;
    }

    private WorkflowTransition addTransition(final WorkflowState from, final WorkflowState to) {
        final WorkflowTransition transition = new WorkflowTransition();
        transition.setFromState(from);
        transition.setToState(to);
        workflow.addTransition(transition);
        return transition;
    }

    @Test
    void findsTheStatesWithOtherNames() {
        assertThat(workflow.findStatesExcept(List.of("Done", "Todo", "Review")))
                .containsExactly(doing);
        assertThat(workflow.findStatesExcept(workflow.stateNames())).isEmpty();
    }

    @Test
    void keepsOnlyTransitionsBetweenRemainingStates() {
        addTransition(todo, doing);
        addTransition(doing, done);
        final WorkflowTransition remaining = addTransition(todo, done);

        workflow.removeTransitionsOf(List.of(doing));

        assertThat(workflow.getTransitions()).containsExactly(remaining);
    }

    @Test
    void resolvesTheInitialStateFromTheRemainingStates() {
        todo.setPosition(0);
        doing.setPosition(1);
        done.setPosition(2);
        addTransition(todo, doing);
        addTransition(doing, done);
        assertThat(workflow.resolveInitialState()).isSameAs(todo);

        workflow.removeTransitionsOf(List.of(todo));
        assertThat(workflow.resolveInitialStateExcept(List.of(todo))).isSameAs(doing);

        workflow.getTransitions().clear();
        assertThat(workflow.resolveInitialStateExcept(List.of(todo, doing, done))).isNull();
    }
}
