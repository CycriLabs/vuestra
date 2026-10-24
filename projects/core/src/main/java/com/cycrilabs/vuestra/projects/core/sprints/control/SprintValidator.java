package com.cycrilabs.vuestra.projects.core.sprints.control;

import java.text.MessageFormat;
import java.time.LocalDate;

import com.cycrilabs.vuestra.projects.api.sprints.entity.InvalidSprintException;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.projects.core.projects.entity.Project;
import com.cycrilabs.vuestra.projects.core.sprints.entity.Sprint;

/**
 * Checks the rules of sprints. A violated rule raises an {@link InvalidSprintException}.
 */
public final class SprintValidator {
    private SprintValidator() {
    }

    /**
     * Sprints can only be created and started in projects with Scrum enabled.
     */
    public static void validateScrumEnabled(final Project project) {
        if (!project.isScrumEnabled()) {
            throw new InvalidSprintException(MessageFormat.format(
                    "Scrum is not enabled for project \"{0}\".", project.getTitle()));
        }
    }

    /**
     * The name of a sprint must not be blank. {@code null} is accepted as it keeps the name on
     * update; on create, bean validation rejects it.
     */
    public static void validateName(final String name) {
        if (name != null && name.isBlank()) {
            throw new InvalidSprintException("The name of a sprint must not be blank.");
        }
    }

    /**
     * The end date of a sprint must not be before its start date. Missing dates are not checked.
     */
    public static void validateDates(final LocalDate startDate, final LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new InvalidSprintException(MessageFormat.format(
                    "The end date {0} of a sprint must not be before its start date {1}.",
                    endDate, startDate));
        }
    }

    /**
     * Completed sprints cannot be changed anymore.
     */
    public static void validateNotCompleted(final Sprint sprint) {
        if (sprint.getState() == SprintState.COMPLETED) {
            throw new InvalidSprintException(MessageFormat.format(
                    "Sprint \"{0}\" is completed and cannot be changed.", sprint.getName()));
        }
    }

    /**
     * Only planned sprints can be deleted.
     */
    public static void validateDeletable(final Sprint sprint) {
        if (sprint.getState() != SprintState.PLANNED) {
            throw new InvalidSprintException(MessageFormat.format(
                    "Sprint \"{0}\" is {1} and cannot be deleted, only planned sprints can.",
                    sprint.getName(), sprint.getState()));
        }
    }
}
