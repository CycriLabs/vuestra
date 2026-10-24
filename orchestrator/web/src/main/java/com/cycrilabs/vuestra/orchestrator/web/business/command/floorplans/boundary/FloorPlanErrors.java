package com.cycrilabs.vuestra.orchestrator.web.business.command.floorplans.boundary;

import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.jax.rs.ext.mappers.ConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FloorPlanVersionConflictException;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.InvalidFloorPlanException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Answers the exceptions of floor plans and desk bookings: unknown organizations, floor plans
 * and bookings with HTTP 404, missing roles with 403 and version conflicts with 409. Rule
 * violations that are raised after the validating task of a process are answered like its
 * validation errors, with 400 and the code {@code VALIDATION_ERROR}.
 */
public final class FloorPlanErrors {
    private static final String VALIDATION_ERROR = "VALIDATION_ERROR";

    private FloorPlanErrors() {
    }

    public static <T> T answer(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e);
        } catch (final OrganizationAccessDeniedException e) {
            throw new ForbiddenException(e.getMessage());
        } catch (final FloorPlanVersionConflictException e) {
            throw new ConflictException(e.getMessage());
        } catch (final InvalidFloorPlanException e) {
            final ProcessErrorResponseDTO errorResponse = new ProcessErrorResponseDTO();
            // clients recognize process errors by their metadata, as for the validating task
            errorResponse.setMetadata(new ProcessResponseMetadataDTO());
            errorResponse.setData(new ProcessErrorDTO(VALIDATION_ERROR, e.getMessage(),
                    e.getDetails()));
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorResponse)
                    .build());
        }
    }

    public static void answer(final VoidCall call) {
        answer(() -> {
            call.run();
            return null;
        });
    }

    @FunctionalInterface
    public interface Call<T> {
        T run() throws DataNotFoundException;
    }

    @FunctionalInterface
    public interface VoidCall {
        void run() throws DataNotFoundException;
    }
}
