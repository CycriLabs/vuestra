package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import java.text.MessageFormat;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.projects.api.sprints.boundary.ProjectSprintsService;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintDTO;
import com.cycrilabs.vuestra.projects.api.sprints.entity.SprintState;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Checks the sprint an issue is planned in when creating or updating the issue, so that the
 * validating task reports an invalid sprint as validation error. The projects module checks the
 * same rules, but only while writing the issue.
 */
@RequiredArgsConstructor
@RequestScoped
public class IssueSprintValidator {
    private final ProjectSprintsService sprintsService;

    /**
     * Rejects sprints that are not sprints of the project or completed, unless the issue already
     * is in the completed sprint.
     *
     * @param projectSlug     the project of the issue
     * @param sprintId        the sprint ID of the request, {@code null} or blank for none
     * @param currentSprintId the current sprint of the issue, {@code null} for a new issue
     */
    public void validate(final String projectSlug, final String sprintId,
            final UUID currentSprintId) {
        if (sprintId == null || sprintId.isBlank()) {
            return;
        }

        final UUID sprintUuid;
        try {
            sprintUuid = UUID.fromString(sprintId);
        } catch (final IllegalArgumentException e) {
            throw new ProcessValidationError("Invalid sprint ID format: " + sprintId);
        }

        final SprintDTO sprint;
        try {
            sprint = sprintsService.read(projectSlug, sprintUuid);
        } catch (final DataNotFoundException e) {
            throw new ProcessValidationError(e.getMessage());
        }
        if (sprint.getState() == SprintState.COMPLETED && !sprintUuid.equals(currentSprintId)) {
            throw new ProcessValidationError(MessageFormat.format(
                    "Sprint \"{0}\" is completed, issues cannot be planned in it anymore.",
                    sprint.getName()));
        }
    }
}
