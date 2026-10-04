package com.cycrilabs.vuestra.accounting.core.accounts.control;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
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
    void allowsAssetClassesOnlyForAssetAccounts() {
        assertThatCode(() -> AccountValidator.validateAssetClass(AccountType.PROPERTY,
                AssetClass.REAL_ESTATE, null)).doesNotThrowAnyException();
        assertThatCode(() -> AccountValidator.validateAssetClass(AccountType.OTHER_ASSET,
                AssetClass.COMMODITY, AssetSubClass.PRECIOUS_METAL)).doesNotThrowAnyException();
        assertThatCode(() -> AccountValidator.validateAssetClass(AccountType.LOAN, null, null))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> AccountValidator.validateAssetClass(AccountType.LOAN,
                AssetClass.REAL_ESTATE, null))
                .isInstanceOf(InvalidAccountException.class);
        assertThatThrownBy(() -> AccountValidator.validateAssetClass(AccountType.CREDIT_CARD,
                null, AssetSubClass.CASH))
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
