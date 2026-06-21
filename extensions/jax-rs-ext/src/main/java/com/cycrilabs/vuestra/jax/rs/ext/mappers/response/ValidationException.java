package com.cycrilabs.vuestra.jax.rs.ext.mappers.response;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import jakarta.ws.rs.BadRequestException;

import lombok.Getter;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * TODO: Should this one be here? I would prefer to have it in validation package, however, then
 * this one needs a dependency on validation.
 */
@Getter
public class ValidationException extends BadRequestException {
    private final APIErrorDTO error;

    public ValidationException(final APIErrorDTO error) {
        super(error.getMessage());

        this.error = error;
    }

    public List<APIErrorDetailDTO> getDetails() {
        return Optional.ofNullable(error.getDetails())
                .orElse(Collections.emptyList());
    }
}
