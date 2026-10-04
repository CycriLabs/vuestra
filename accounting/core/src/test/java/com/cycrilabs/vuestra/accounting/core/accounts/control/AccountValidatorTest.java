package com.cycrilabs.vuestra.accounting.core.accounts.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;

class AccountValidatorTest {
    @Test
    void allowsMissingDetails() {
        assertThatCode(() -> AccountValidator.validateDetailsMatchType(AccountType.LOAN, List.of()))
                .doesNotThrowAnyException();
    }

    @Test
    void allowsDetailsOfOwnType() {
        assertThatCode(() -> AccountValidator.validateDetailsMatchType(AccountType.CREDIT_CARD,
                List.of(AccountType.CREDIT_CARD))).doesNotThrowAnyException();
    }

    @Test
    void rejectsDetailsOfOtherType() {
        assertThatThrownBy(() -> AccountValidator.validateDetailsMatchType(AccountType.DEPOSITORY,
                List.of(AccountType.VEHICLE)))
                .isInstanceOf(InvalidAccountException.class)
                .hasMessageContaining("VEHICLE");
        assertThatThrownBy(() -> AccountValidator.validateDetailsMatchType(AccountType.LOAN,
                List.of(AccountType.LOAN, AccountType.PROPERTY)))
                .isInstanceOf(InvalidAccountException.class);
    }

    @Test
    void rejectsCurrencyChange() {
        final Account account = new Account();
        account.setCurrency("EUR");
        assertThatCode(() -> AccountValidator.validateCurrencyUnchanged(null, account))
                .doesNotThrowAnyException();
        assertThatCode(() -> AccountValidator.validateCurrencyUnchanged("EUR", account))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> AccountValidator.validateCurrencyUnchanged("USD", account))
                .isInstanceOf(InvalidAccountException.class);
    }
}
