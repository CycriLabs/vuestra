package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import java.util.stream.Stream;

import jakarta.ws.rs.BadRequestException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class AccountingTaskErrorsTest {
    private static final UUID ID = UUID.fromString("00000000-0000-4000-8000-000000000001");

    @Test
    void acceptsSuccessfulCalls() {
        assertThatCode(() -> {
            AccountingTaskErrors.requireExisting("Tag", ID, () -> {
            });
            AccountingTaskErrors.reportExpected("Could not update tag", () -> {
            });
        }).doesNotThrowAnyException();
    }

    @Test
    void reportsUnknownEntityWithItsNameAndId() {
        assertThatThrownBy(() -> AccountingTaskErrors.requireExisting("Tag", ID, () -> {
            throw new DataNotFoundException("No entity.");
        }))
                .isInstanceOf(ProcessValidationError.class)
                .hasMessage("Tag with ID \"" + ID + "\" not found.");
    }

    @Test
    void reportsMissingDataOfChangeAsValidationError() {
        assertThatThrownBy(() -> AccountingTaskErrors.reportExpected("Could not update", () -> {
            throw new DataNotFoundException("Merchant does not exist");
        }))
                .isInstanceOf(ProcessValidationError.class)
                .hasMessage("Could not update: Merchant does not exist");
    }

    @ParameterizedTest
    @MethodSource("violatedRules")
    void reportsViolatedRulesAsBadRequest(final RuntimeException exception) {
        assertThatThrownBy(() -> AccountingTaskErrors.reportExpected("Could not update", () -> {
            throw exception;
        }))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Could not update: Rule violated")
                .hasCause(exception);
    }

    static Stream<RuntimeException> violatedRules() {
        return Stream.of(new InvalidCategoryException("Rule violated"),
                new InvalidTransactionException("Rule violated"));
    }

    @Test
    void passesUnexpectedExceptionsOn() {
        final RuntimeException exception = new NullPointerException("internal");

        assertThatThrownBy(() -> AccountingTaskErrors.requireExisting("Tag", ID, () -> {
            throw exception;
        })).isSameAs(exception);
        assertThatThrownBy(() -> AccountingTaskErrors.reportExpected("Could not update", () -> {
            throw exception;
        })).isSameAs(exception);
    }
}
