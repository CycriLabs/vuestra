package com.cycrilabs.vuestra.validation.mapper;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;

public class ConstraintViolationMapper {
    /**
     * Maps the {@link ConstraintViolation}s to {@link APIErrorDetailDTO}s.
     *
     * @param constraintViolations the violations to map
     * @return the mapped violations
     */
    public List<APIErrorDetailDTO> map(final Set<ConstraintViolation<?>> constraintViolations) {
        return constraintViolations
                .stream()
                .map(this::map)
                .toList();
    }

    /**
     * Maps a {@link ConstraintViolation} to an {@link APIErrorDetailDTO}.
     *
     * @param constraintViolation the violation to map
     * @return the mapped violation
     */
    public APIErrorDetailDTO map(final ConstraintViolation<?> constraintViolation) {
        return APIErrorDetailDTO.builder()
                .detail(constraintViolation.getMessage())
                .source(constraintViolation.getPropertyPath().toString())
                .value(constraintViolation.getInvalidValue())
                .build();
    }
}
