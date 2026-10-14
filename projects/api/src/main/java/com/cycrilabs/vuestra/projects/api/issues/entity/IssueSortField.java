package com.cycrilabs.vuestra.projects.api.issues.entity;

import java.util.Arrays;
import java.util.Optional;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Fields an issue list can be sorted by. Enum valued fields ({@link #TYPE} and
 * {@link #PRIORITY}) are sorted by the declaration order of their enum constants, e.g. ascending
 * by priority lists {@link IssuePriority#URGENT} issues first. Workflow states are sorted by their
 * position within the workflow.
 */
@Getter
@RequiredArgsConstructor
public enum IssueSortField {
    BUSINESS_ID("businessId"),
    TITLE("title"),
    TYPE("type"),
    PRIORITY("priority"),
    WORKFLOW_STATE("workflowState"),
    ASSIGNEE("assignee"),
    START_DATE("startDate"),
    DUE_DATE("dueDate"),
    ESTIMATION("estimation"),
    CREATED("created"),
    UPDATED("updated");

    /**
     * The name of the field as used in sort query parameters.
     */
    private final String fieldName;

    /**
     * Returns the sort field with the given field name.
     *
     * @param fieldName the name of the field as used in sort query parameters
     * @return the sort field, or an empty optional if there is no field with the given name
     */
    public static Optional<IssueSortField> fromFieldName(final String fieldName) {
        return Arrays.stream(values())
                .filter(field -> field.fieldName.equals(fieldName))
                .findFirst();
    }
}
