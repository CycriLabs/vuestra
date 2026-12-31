package com.cycrilabs.vuestra.validation.mapper;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import jakarta.ws.rs.core.Response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * API Error class that represents all exceptions as data transfer object. This creates a unified
 * interface for all exceptions that are thrown throughout the using REST API.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class APIErrorDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1;

    /**
     * HTTP Status code.
     */
    private int statusCode;
    /**
     * Descriptive reason based on the HTTP status code.
     */
    private String reasonPhrase;
    /**
     * Mapped HTTP status family derived from the HTTP status code.
     */
    private Response.Status.Family family;
    /**
     * An error code that is related to code throwing the exception, if available.
     * TODO(Marc): create a concept on how this is used throughout the platform and provides additional value
     */
    private String errorCode;
    /**
     * General error message.
     */
    private String message;
    /**
     * Additional details on the occurred exception, e.g. constraint violations.
     */
    private List<APIErrorDetailDTO> details;

    public static class APIErrorDTOBuilder {
        public APIErrorDTOBuilder status(final Response.StatusType status) {
            statusCode = status.getStatusCode();
            reasonPhrase = status.getReasonPhrase();
            family = status.getFamily();
            return this;
        }
    }
}
