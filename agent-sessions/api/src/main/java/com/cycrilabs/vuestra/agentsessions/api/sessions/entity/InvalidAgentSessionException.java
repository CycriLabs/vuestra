package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.io.Serial;
import java.util.List;

import lombok.Getter;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * A session, its files, or a query for sessions violate the rules; {@link #getDetails()} holds one
 * entry per problem, with the field concerned in {@code source}.
 */
@Getter
public class InvalidAgentSessionException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    public static final String ERROR_CODE = "INVALID_AGENT_SESSION";

    private final transient List<APIErrorDetailDTO> details;

    public InvalidAgentSessionException(final List<APIErrorDetailDTO> details) {
        super(String.join(" ", details.stream().map(APIErrorDetailDTO::getDetail).toList()));
        this.details = List.copyOf(details);
    }

    public InvalidAgentSessionException(final String source, final String message) {
        this(List.of(detail(source, message)));
    }

    /**
     * Creates the description of one problem.
     *
     * @param source
     *         the field concerned
     */
    public static APIErrorDetailDTO detail(final String source, final String message) {
        return APIErrorDetailDTO.builder()
                .errorCode(ERROR_CODE)
                .source(source)
                .detail(message)
                .build();
    }
}
