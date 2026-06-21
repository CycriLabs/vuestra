package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

import jakarta.ws.rs.core.Response;

import org.assertj.core.api.AbstractAssert;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;

public class ResponseApiErrorAssert extends AbstractAssert<ResponseApiErrorAssert, Response> {
    public static ResponseApiErrorAssert assertThat(final Response actual) {
        return new ResponseApiErrorAssert(actual);
    }

    protected ResponseApiErrorAssert(final Response response) {
        super(response, ResponseApiErrorAssert.class);
    }

    public ResponseApiErrorAssert hasApiError(final Response.Status expectedStatus,
            final String expectedMessage) {
        isNotNull();

        assertEquals(expectedStatus.getStatusCode(), actual.getStatus());
        assertInstanceOf(APIErrorDTO.class, actual.getEntity());

        final APIErrorDTO entity = (APIErrorDTO) actual.getEntity();
        assertEquals(expectedStatus.getStatusCode(), entity.getStatusCode());
        assertEquals(expectedStatus.getFamily(), entity.getFamily());
        assertEquals(expectedStatus.getReasonPhrase(), entity.getReasonPhrase());
        assertEquals(expectedMessage, entity.getMessage());

        return this;
    }
}
