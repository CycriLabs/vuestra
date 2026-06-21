package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.Min;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class ConstraintViolationExceptionMapperTest extends AbstractExceptionMapperTestBase {

    static class TestDTO {
        @Min(100)
        int minimum;
    }

    @Override
    protected Class<? extends ExceptionMapper<?>> getMapper() {
        return ConstraintViolationExceptionMapper.class;
    }

    @Test
    void testMapper() {
        final TestDTO testDTO = new TestDTO();
        testDTO.minimum = 90;

        try (final Response result = exceptionHandler.handleException(httpRequest,
                new ConstraintViolationException(validate(testDTO)))) {
            assertEquals(result.getStatus(), Response.Status.BAD_REQUEST.getStatusCode());

            final APIErrorDTO errorDTO = (APIErrorDTO) result.getEntity();
            assertEquals(1, errorDTO.getDetails().size());

            final APIErrorDetailDTO errorDetailDTO = errorDTO.getDetails().getFirst();
            assertFalse(errorDetailDTO.getDetail().isBlank());
            assertNull(errorDetailDTO.getErrorCode());
            assertEquals("minimum", errorDetailDTO.getSource());
            assertEquals(Integer.valueOf(testDTO.minimum), errorDetailDTO.getValue());
        }
    }

    private Set<ConstraintViolation<TestDTO>> validate(final TestDTO object) {
        try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            return validatorFactory.getValidator().validate(object);
        }
    }
}
