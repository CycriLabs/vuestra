package com.cycrilabs.vuestra.orchestrator.core.business.command.floorplans.tasks;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Runs a call of the floor plans service within a task, reporting the domain exceptions of the
 * validating task as {@link ProcessValidationError}, with the details of an
 * {@link InvalidFloorPlanException}.
 * <p>
 * Passed on instead, to be answered by the resource: an {@link OrganizationAccessDeniedException}
 * (HTTP 403), a {@link FloorPlanVersionConflictException} (HTTP 409) and an
 * {@link InvalidFloorPlanException} of the executing task (HTTP 400). The latter arises if the
 * rules are violated between both tasks, e.g. by a parallel booking, and the executing task has
 * no error boundary event.
 */
public final class FloorPlanTaskErrors {
    private FloorPlanTaskErrors() {
    }

    public static <T> T reportAsValidationError(final boolean validateOnly, final Call<T> call) {
        try {
            return call.run();
        } catch (final InvalidFloorPlanException e) {
            if (!validateOnly) {
                throw e;
            }
            throw new ProcessValidationError(e.getDetails());
        } catch (final DataNotFoundException | InvalidOrganizationException e) {
            throw new ProcessValidationError(e.getMessage());
        }
    }

    @FunctionalInterface
    public interface Call<T> {
        T run() throws DataNotFoundException;
    }
}
