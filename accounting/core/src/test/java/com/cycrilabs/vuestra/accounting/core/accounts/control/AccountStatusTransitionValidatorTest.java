package com.cycrilabs.vuestra.accounting.core.accounts.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountStatus;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;

class AccountStatusTransitionValidatorTest {
    private final AccountStatusTransitionValidator validator =
            new AccountStatusTransitionValidator();

    private static Account account(final AccountStatus status) {
        final Account account = new Account();
        account.setStatus(status);
        return account;
    }

    @ParameterizedTest
    @CsvSource({
            "ACTIVE, ACTIVE",
            "ACTIVE, INACTIVE",
            "ACTIVE, CLOSED",
            "INACTIVE, ACTIVE",
            "INACTIVE, CLOSED",
            "CLOSED, CLOSED",
    })
    void allowsTransition(final AccountStatus current, final AccountStatus next) {
        assertThatCode(() -> validator.validateTransition(account(current), next))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @CsvSource({
            "CLOSED, ACTIVE",
            "CLOSED, INACTIVE",
    })
    void rejectsTransition(final AccountStatus current, final AccountStatus next) {
        assertThatThrownBy(() -> validator.validateTransition(account(current), next))
                .isInstanceOf(InvalidAccountException.class);
    }
}
