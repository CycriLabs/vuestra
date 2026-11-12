package com.cycrilabs.vuestra.batch.processing.api.common;

import java.io.Serial;
import java.util.List;

import lombok.Getter;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * A request to the batch management violates its rules; {@link #getDetails()} holds one entry per
 * problem, with the request field in {@code source} where a single field is concerned, e.g.
 * {@code parameters.days}.
 */
@Getter
public class InvalidBatchRequestException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    public static final String ERROR_CODE = "INVALID_BATCH_REQUEST";

    private final transient List<APIErrorDetailDTO> details;

    public InvalidBatchRequestException(final List<APIErrorDetailDTO> details) {
        super(String.join(" ", details.stream().map(APIErrorDetailDTO::getDetail).toList()));
        this.details = List.copyOf(details);
    }

    public InvalidBatchRequestException(final String message) {
        this(List.of(detail(null, message)));
    }

    /**
     * Creates the description of one problem.
     *
     * @param source the request field concerned, or {@code null}
     */
    public static APIErrorDetailDTO detail(final String source, final String message) {
        return APIErrorDetailDTO.builder()
                .errorCode(ERROR_CODE)
                .source(source)
                .detail(message)
                .build();
    }
}
