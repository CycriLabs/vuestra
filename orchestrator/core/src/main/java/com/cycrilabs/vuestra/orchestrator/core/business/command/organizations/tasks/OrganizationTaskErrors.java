package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.tasks;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidTeamException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Runs a call of the organizations, employees or teams service within a task, reporting the
 * domain exceptions as {@link ProcessValidationError}, with the details of an
 * {@link InvalidTeamException}. An {@link OrganizationAccessDeniedException} is
 * passed on instead, so that the caller can answer it with HTTP 403; it is raised e.g. if an admin
 * tries to grant or revoke the role owner.
 */
final class OrganizationTaskErrors {
    private OrganizationTaskErrors() {
    }

    static <T> T reportAsValidationError(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException | DuplicateEntityKeyException
                       | InvalidOrganizationException | InvalidEmploymentException e) {
            throw new ProcessValidationError(e.getMessage());
        } catch (final InvalidTeamException e) {
            throw new ProcessValidationError(e.getDetails());
        }
    }

    @FunctionalInterface
    interface Call<T> {
        T run() throws DataNotFoundException, DuplicateEntityKeyException;
    }
}
