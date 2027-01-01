package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionItemDTO;

/**
 * Lives here, as the API module has no implementation of bean validation.
 */
class UpdateDraftTransactionDTOTest {
    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();

    private final Validator validator = FACTORY.getValidator();
    private final UpdateDraftTransactionDTO payload = new UpdateDraftTransactionDTO();

    UpdateDraftTransactionDTOTest() {
        payload.setTransactionId(UUID.randomUUID());
    }

    @AfterAll
    static void close() {
        FACTORY.close();
    }

    @Test
    void needsOnlyTheTransactionId() {
        assertThat(invalidPaths()).isEmpty();

        payload.setTransactionId(null);

        assertThat(invalidPaths()).containsExactly("transactionId");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", " ", " \n\t" })
    void rejectsABlankDescription(final String description) {
        payload.setDescription(description);

        assertThat(invalidPaths()).containsExactly("description");
    }

    @ParameterizedTest
    @ValueSource(strings = { "Bakery", " Bakery ", "Bakery\nMain street" })
    void acceptsADescriptionWithText(final String description) {
        payload.setDescription(description);

        assertThat(invalidPaths()).isEmpty();
    }

    @Test
    void rejectsItemsWithoutIdOrAmount() {
        final UpdateDraftTransactionItemDTO withoutId = new UpdateDraftTransactionItemDTO();
        withoutId.setAmount(BigDecimal.ONE);
        final UpdateDraftTransactionItemDTO withoutAmount = new UpdateDraftTransactionItemDTO();
        withoutAmount.setId(UUID.randomUUID());
        payload.setItems(List.of(withoutId, withoutAmount));

        assertThat(invalidPaths()).containsExactlyInAnyOrder("items[0].id", "items[1].amount");
    }

    @Test
    void rejectsItemsThatAreNull() {
        payload.setItems(Collections.singletonList(null));

        assertThat(invalidPaths()).hasSize(1);
    }

    private List<String> invalidPaths() {
        return validator.validate(payload)
                .stream()
                .map(violation -> violation.getPropertyPath().toString())
                .toList();
    }
}
