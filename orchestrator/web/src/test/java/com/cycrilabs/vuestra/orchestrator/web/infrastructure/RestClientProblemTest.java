package com.cycrilabs.vuestra.orchestrator.web.infrastructure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.ws.rs.ClientErrorException;

import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.jax.rs.ext.mappers.WebApplicationExceptionMapper;

/**
 * {@link WebApplicationExceptionMapper} recognizes exceptions of the REST client by a name. This test
 * uses the real class of Quarkus, so it fails if an update of Quarkus changes that name.
 */
class RestClientProblemTest {
    @Test
    void recognizesExceptionOfQuarkusRestClient() {
        assertTrue(WebApplicationExceptionMapper.isRestClientProblem(
                ClientWebApplicationException.class));
        assertFalse(WebApplicationExceptionMapper.isRestClientProblem(ClientErrorException.class));
    }
}
