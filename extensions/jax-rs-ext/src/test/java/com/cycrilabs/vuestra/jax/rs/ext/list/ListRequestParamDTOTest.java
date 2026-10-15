package com.cycrilabs.vuestra.jax.rs.ext.list;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.service.api.common.SortOrder;

class ListRequestParamDTOTest {
    @Test
    void shouldNotHaveErrorsWithValidParams() {
        final ListRequestParamDTO listRequestParamDTO = new ListRequestParamDTO();
        listRequestParamDTO.setTop(Integer.valueOf(100));
        listRequestParamDTO.setSkip(Integer.valueOf(40));

        final Set<ConstraintViolation<ListRequestParamDTO>> validate =
                validate(listRequestParamDTO);
        assertEquals(0, validate.size());
    }

    @Test
    void shouldHaveErrorsWithInvalidParams() {
        final ListRequestParamDTO listRequestParamDTO = new ListRequestParamDTO();
        listRequestParamDTO.setTop(Integer.valueOf(-100));
        listRequestParamDTO.setSkip(Integer.valueOf(-10));

        final Set<ConstraintViolation<ListRequestParamDTO>> validate =
                validate(listRequestParamDTO);
        assertEquals(2, validate.size());
    }

    @Test
    void shouldSupportBuilderPattern() {
        final ListRequestParamDTO params = ListRequestParamDTO.builder()
                .top(Integer.valueOf(55))
                .skip(Integer.valueOf(25))
                .sort(List.of(SortQueryParamDTO.builder()
                        .field("name")
                        .order(SortOrder.DESC)
                        .build()
                ))
                .build();

        assertEquals(55, params.getTop().intValue());
        assertEquals(25, params.getSkip().intValue());
        assertEquals(1, params.getSort().size());
        assertEquals("name", params.getSort().iterator().next().getField());
        assertEquals(SortOrder.DESC, params.getSort().iterator().next().getOrder());
    }

    public <T> Set<ConstraintViolation<T>> validate(final T dto) {
        try (final ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory()) {
            final Validator validator = validatorFactory.getValidator();
            return validator.validate(dto);
        }
    }
}
