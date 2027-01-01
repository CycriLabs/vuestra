package com.cycrilabs.vuestra.mcp.core.infrastructure;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.service.api.exception.AbstractEntityException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Turns failures caused by the input of a tool call into a message for the model.
 */
final class ToolErrors {
    private ToolErrors() {
    }

    /**
     * Describes the failure if the caller can fix it by changing the input.
     *
     * @param failure the failure of the tool call
     * @return the message for the model, empty for internal failures
     */
    static Optional<String> describe(final Throwable failure) {
        return switch (failure) {
            case final AbstractEntityException e -> Optional.ofNullable(e.getMessage());
            case final NoSuchEntityException e -> Optional.ofNullable(e.getMessage());
            case final InvalidAgentSessionException e -> Optional.ofNullable(e.getMessage());
            case final ConstraintViolationException e -> Optional.of(violations(e));
            case final WebApplicationException e when isClientError(e.getResponse()) ->
                    Optional.of(clientError(e));
            default -> Optional.empty();
        };
    }

    private static boolean isClientError(final Response response) {
        return response != null
                && response.getStatusInfo().getFamily() == Response.Status.Family.CLIENT_ERROR;
    }

    private static String violations(final ConstraintViolationException e) {
        final Collection<ConstraintViolation<?>> violations = e.getConstraintViolations();
        if (violations == null || violations.isEmpty()) {
            return e.getMessage();
        }
        return "Invalid input: " + violations.stream()
                .map(v -> v.getPropertyPath() + " " + v.getMessage())
                .sorted()
                .collect(Collectors.joining("; "));
    }

    private static String clientError(final WebApplicationException e) {
        final Response response = e.getResponse();
        // the default message of a WebApplicationException is "HTTP <status> <reason>"
        final String reason = e.getMessage() == null || e.getMessage().startsWith("HTTP ")
                              ? response.getStatusInfo().getReasonPhrase()
                              : e.getMessage();
        if (!response.hasEntity()
                || !(response.getEntity() instanceof final ProcessErrorResponseDTO error)) {
            return reason;
        }
        return switch (error.getData()) {
            case final ProcessErrorDTO data -> processError(reason, data.getMessage(),
                    data.getDetails());
            case final Map<?, ?> data -> processError(reason, data.get("message"),
                    data.get("details"));
            case null, default -> reason;
        };
    }

    private static String processError(final String reason, final Object message,
            final Object details) {
        final String text = message == null ? reason : message.toString();
        return details == null ? text : text + " (" + details + ")";
    }
}
