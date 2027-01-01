package com.cycrilabs.vuestra.persons.api.dashboards.entity;

import java.io.Serial;
import java.util.List;

import lombok.Getter;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * Widgets of a request violate their rules; {@link #getDetails()} holds one entry per problem, with
 * the request field concerned in {@code source}, e.g. {@code widgets[1].config}.
 */
@Getter
public class InvalidWidgetException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;
    public static final String ERROR_CODE = "INVALID_WIDGET";

    private final transient List<APIErrorDetailDTO> details;

    public InvalidWidgetException(final List<APIErrorDetailDTO> details) {
        super(String.join(" ", details.stream().map(APIErrorDetailDTO::getDetail).toList()));
        this.details = List.copyOf(details);
    }

    /**
     * Creates the description of one problem.
     */
    public static APIErrorDetailDTO detail(final String source, final String message) {
        return APIErrorDetailDTO.builder()
                .errorCode(ERROR_CODE)
                .source(source)
                .detail(message)
                .build();
    }
}
