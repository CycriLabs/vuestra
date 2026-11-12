package com.cycrilabs.vuestra.orchestrator.web.business.command.accounting.boundary;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.DuplicateWatchlistGroupException;
import com.cycrilabs.vuestra.accounting.api.watchlist.entity.InvalidWatchlistGroupException;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.jax.rs.ext.mappers.ConflictException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Answers the exceptions of watchlist commands: unknown groups and unwatched securities with
 * HTTP 404 and duplicate group names with 409. An invalid order of the groups, which is only
 * detected by the executing task of its process, is answered like a validation error, with 400
 * and the code {@code VALIDATION_ERROR}.
 */
final class WatchlistErrors {
    private static final String VALIDATION_ERROR = "VALIDATION_ERROR";

    private WatchlistErrors() {
    }

    static <T> T answer(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final DuplicateWatchlistGroupException e) {
            throw new ConflictException(e.getMessage());
        } catch (final InvalidWatchlistGroupException e) {
            final ProcessErrorResponseDTO errorResponse = new ProcessErrorResponseDTO();
            // clients recognize process errors by their metadata, as for the validating task
            errorResponse.setMetadata(new ProcessResponseMetadataDTO());
            errorResponse.setData(new ProcessErrorDTO(VALIDATION_ERROR, e.getMessage(), null));
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                    .entity(errorResponse)
                    .build());
        }
    }

    @FunctionalInterface
    interface Call<T> {
        T run() throws DataNotFoundException;
    }
}
