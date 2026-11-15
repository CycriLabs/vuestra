package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

import java.io.Serial;
import java.util.List;

import com.cycrilabs.vuestra.batch.processing.api.common.InvalidBatchRequestException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Parameters of a batch job are unknown, missing or invalid; the details name the parameter as
 * {@code parameters.<name>}.
 */
public class InvalidBatchJobParametersException extends InvalidBatchRequestException {
    @Serial
    private static final long serialVersionUID = 1L;

    public InvalidBatchJobParametersException(final List<APIErrorDetailDTO> details) {
        super(details);
    }

    /**
     * The request field of a parameter, used as source of its problems.
     */
    public static String source(final String parameterName) {
        return "parameters." + parameterName;
    }
}
