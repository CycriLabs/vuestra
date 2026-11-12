package com.cycrilabs.vuestra.orchestrator.web.business.command.batches.boundary;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Answers the exceptions the executing task of a batch command passes on: unknown jobs,
 * executions and schedules with 404, rule violations like the validation errors of the
 * validating task, with 400 and the code {@code VALIDATION_ERROR}.
 */
public final class BatchErrors {
    private static final String VALIDATION_ERROR = "VALIDATION_ERROR";

    private BatchErrors() {
    }

    public static <T> T answer(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidBatchRequestException e) {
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

    /**
     * Answers an invalid query with 400 and one detail per problem, like the other query errors
     * of the platform; a single problem becomes the message shown to the user.
     */
    public static WebApplicationException badRequest(final InvalidBatchRequestException e) {
        return new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                .entity(APIErrorDTO.builder()
                        .status(Response.Status.BAD_REQUEST)
                        .errorCode(InvalidBatchRequestException.ERROR_CODE)
                        .message(e.getMessage())
                        .details(e.getDetails())
                        .build())
                .type(MediaType.APPLICATION_JSON)
                .build());
    }

    @FunctionalInterface
    public interface Call<T> {
        T run() throws DataNotFoundException;
    }
}
