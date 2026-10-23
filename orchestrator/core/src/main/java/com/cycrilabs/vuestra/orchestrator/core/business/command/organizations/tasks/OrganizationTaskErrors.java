package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.tasks;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Runs a call of the organizations or employees service within a task, reporting the domain
 * exceptions as {@link ProcessValidationError}. Access is checked before the process is started,
 * so access errors only occur if the access changed meanwhile.
 */
final class OrganizationTaskErrors {
    private OrganizationTaskErrors() {
    }

    static <T> T reportAsValidationError(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException | DuplicateEntityKeyException
                       | OrganizationAccessDeniedException | InvalidOrganizationException
                       | InvalidEmploymentException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }

    @FunctionalInterface
    interface Call<T> {
        T run() throws DataNotFoundException, DuplicateEntityKeyException;
    }
}
