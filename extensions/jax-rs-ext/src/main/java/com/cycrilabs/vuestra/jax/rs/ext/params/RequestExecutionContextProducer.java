package com.cycrilabs.vuestra.jax.rs.ext.params;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;

import com.cycrilabs.vuestra.service.api.execution.RequestExecutionContext;
import com.cycrilabs.vuestra.service.api.execution.ValidationMode;

@RequestScoped
public class RequestExecutionContextProducer {
    @Inject
    UriInfo uriInfo;

    @Produces
    @RequestScoped
    public RequestExecutionContext createExecutionContext() {
        final Map<String, String> queryParams = createQueryParams();
        return RequestExecutionContext.builder()
                .validateOnly(Optional.ofNullable(queryParams.get(ExecutionParamDTO.VALIDATE_ONLY))
                        .map(Boolean::valueOf)
                        .orElse(Boolean.FALSE)
                        .booleanValue())
                .validation(Optional.ofNullable(queryParams.get(ExecutionParamDTO.VALIDATION))
                        .map(ValidationMode::fromString)
                        .orElse(ValidationMode.DEFAULT))
                .build();
    }

    private Map<String, String> createQueryParams() {
        final MultivaluedMap<String, String> queryParams;
        try {
            queryParams = uriInfo.getQueryParameters();
        } catch (final IllegalStateException e) {
            // no REST request in progress, e.g. in a batch job: the defaults apply
            return Map.of();
        }

        // Convert MultivaluedMap to a regular Map (taking first value if multiple exist)
        final Map<String, String> params = new HashMap<>();
        for (final String key : queryParams.keySet()) {
            params.put(key, queryParams.getFirst(key));
        }

        return params;
    }
}
