package com.cycrilabs.vuestra.orchestrator.web.business.command.batches.boundary;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Answers the exceptions of batch-processing: unknown jobs, executions and schedules with 404,
 * invalid requests with 400, the code {@code INVALID_BATCH_REQUEST} and one detail per problem,
 * whose source names the request field concerned, e.g. {@code parameters.days}.
 */
public final class BatchErrors {
    private BatchErrors() {
    }

    public static <T> T answer(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidBatchRequestException e) {
            throw badRequest(e);
        }
    }

    /**
     * Answers an invalid request with 400 and one detail per problem, like the other errors of
     * the platform; a single problem becomes the message shown to the user.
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
