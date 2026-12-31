package com.cycrilabs.vuestra.projects.core.workflows.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;

/**
 * Represents a workflow consisting of named states and allowed transitions between them.
 * A workflow defines a customizable state lifecycle that can be applied to issues within a project.
 * Each workflow has a unique name and contains a set of states and valid transitions.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_workflow_name", columnNames = { Workflow.COLUMN_NAME })
})
public class Workflow extends BaseEntity {
    public static final String COLUMN_NAME = "name";

    @NotBlank
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String description;
    private boolean standard;
    private boolean deleted;
    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.EAGER)
    private List<WorkflowState> states = new ArrayList<>();
    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true,
            fetch = FetchType.EAGER)
    private List<WorkflowTransition> transitions = new ArrayList<>();
    @OneToMany(mappedBy = "workflow", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Project> projects = new ArrayList<>();

    public void addState(final WorkflowState state) {
        states.add(state);
        state.setWorkflow(this);
    }

    public void addTransition(final WorkflowTransition transition) {
        transitions.add(transition);
        transition.setWorkflow(this);
    }

    /**
     * Get all valid transitions from a given state.
     *
     * @param fromState the state to find transitions from
     * @return list of transitions starting from the given state
     */
    public List<WorkflowTransition> getValidTransitionsFrom(final WorkflowState fromState) {
        return transitions.stream()
                .filter(t -> t.getFromState().equals(fromState))
                .toList();
    }

    /**
     * Get all valid transitions to a given state.
     *
     * @param toState the state to find transitions to
     * @return list of transitions ending at the given state
     */
    public List<WorkflowTransition> getValidTransitionsTo(final WorkflowState toState) {
        return transitions.stream()
                .filter(t -> t.getToState().equals(toState))
                .toList();
    }

    /**
     * Resolve the initial state for this workflow definition.
     * <p>
     * The algorithm first prefers states without incoming transitions because they
     * represent an entry point into the workflow. If multiple such states exist,
     * the state with the lowest position is chosen as a deterministic tie-breaker.
     * When every state has at least one incoming transition (for example in cyclic
     * workflows), the state with the lowest position is used as a fallback. If the
     * workflow has no states, this method returns null.
     *
     * @return the resolved initial state, or null when the workflow has no states
     */
    public WorkflowState resolveInitialState() {
        return resolveInitialStateExcept(List.of());
    }

    /**
     * Resolve the initial state like {@link #resolveInitialState()}, as if the given states,
     * which must not have transitions, were not part of the workflow.
     *
     * @return the resolved initial state, or null when no other state remains
     */
    public WorkflowState resolveInitialStateExcept(final Collection<WorkflowState> ignoredStates) {
        final List<WorkflowState> candidates = states.stream()
                .filter(state -> !ignoredStates.contains(state))
                .toList();
        return candidates.stream()
                .filter(this::hasNoIncomingTransitions)
                .min(Comparator.comparing(WorkflowState::getPosition,
                        Comparator.nullsLast(Integer::compareTo)))
                .orElseGet(() -> candidates.stream()
                        .min(Comparator.comparing(WorkflowState::getPosition,
                                Comparator.nullsLast(Integer::compareTo)))
                        .orElse(null));
    }

    /**
     * Check if a transition is valid between two states.
     *
     * @param fromState the source state
     * @param toState the destination state
     * @return true if a transition exists from fromState to toState
     */
    public boolean isTransitionValid(final WorkflowState fromState, final WorkflowState toState) {
        return transitions.stream()
                .anyMatch(t -> t.getFromState().equals(fromState)
                        && t.getToState().equals(toState));
    }

    /**
     * Find a state by name.
     *
     * @param name the state name
     * @return the state with the given name, or null if not found
     */
    public WorkflowState findStateByName(final String name) {
        return states.stream()
                .filter(s -> s.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * Collect the names of all states.
     */
    public Set<String> stateNames() {
        return states.stream()
                .map(WorkflowState::getName)
                .collect(Collectors.toSet());
    }

    /**
     * Find the states with other names than the given ones.
     */
    public List<WorkflowState> findStatesExcept(final Collection<String> names) {
        return states.stream()
                .filter(s -> !names.contains(s.getName()))
                .toList();
    }

    /**
     * Remove the transitions from or to one of the given states.
     */
    public void removeTransitionsOf(final Collection<WorkflowState> removedStates) {
        transitions.removeIf(t -> removedStates.contains(t.getFromState())
                || removedStates.contains(t.getToState()));
    }

    /**
     * Check whether a state can be entered only as the starting point of the
     * workflow.
     *
     * @param state the state to inspect
     * @return true if no transition targets the given state
     */
    private boolean hasNoIncomingTransitions(final WorkflowState state) {
        return getValidTransitionsTo(state).isEmpty();
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Workflow)) {
            return false;
        }
        return getId() != null && getId().equals(((Workflow) o).getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
