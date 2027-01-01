package com.cycrilabs.vuestra.orchestrator.web.business.command.profile;

import java.util.function.Supplier;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.persons.api.dashboards.entity.InvalidWidgetException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

/**
 * Answers the exceptions of dashboards: invalid widgets with 400, the code {@code INVALID_WIDGET}
 * and one detail per problem.
 */
final class UserDashboardErrors {
    private UserDashboardErrors() {
    }

    static <T> T answer(final Supplier<T> call) {
        try {
            return call.get();
        } catch (final InvalidWidgetException e) {
            throw new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                    .entity(APIErrorDTO.builder()
                            .status(Response.Status.BAD_REQUEST)
                            .errorCode(InvalidWidgetException.ERROR_CODE)
                            .message(e.getMessage())
                            .details(e.getDetails())
                            .build())
                    .type(MediaType.APPLICATION_JSON)
                    .build());
        }
    }
}
