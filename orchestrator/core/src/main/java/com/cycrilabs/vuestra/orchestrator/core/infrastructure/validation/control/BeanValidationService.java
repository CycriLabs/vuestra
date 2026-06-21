package com.cycrilabs.vuestra.orchestrator.core.infrastructure.validation.control;

import java.util.List;
import java.util.Set;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;
import com.cycrilabs.vuestra.validation.mapper.ConstraintViolationMapper;

@RequestScoped
public class BeanValidationService {
    private final Validator validator;
    private final ConstraintViolationMapper mapper;

    @Inject
    public BeanValidationService(final Validator validator) {
        this.validator = validator;
        this.mapper = new ConstraintViolationMapper();
    }

    public List<APIErrorDetailDTO> validate(final Object payload) {
        final Set<ConstraintViolation<Object>> validate = validator.validate(payload);
        return validate.stream()
                .map(mapper::map)
                .toList();
    }
}
