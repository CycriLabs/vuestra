package com.cycrilabs.vuestra.accounting.api.accounts.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AccountTypeTest {
    @ParameterizedTest
    @CsvSource({
            "DEPOSITORY, ASSET, CASH",
            "INVESTMENT, ASSET, INVESTMENT",
            "CRYPTO, ASSET, INVESTMENT",
            "PROPERTY, ASSET, NON_CASH",
            "VEHICLE, ASSET, NON_CASH",
            "OTHER_ASSET, ASSET, NON_CASH",
            "CREDIT_CARD, LIABILITY, CASH",
            "LOAN, LIABILITY, NON_CASH",
            "OTHER_LIABILITY, LIABILITY, NON_CASH",
    })
    void derivesClassificationAndBalanceType(final AccountType type,
            final AccountClassification classification, final AccountBalanceType balanceType) {
        assertThat(type.classification()).isEqualTo(classification);
        assertThat(type.balanceType()).isEqualTo(balanceType);
        assertThat(type.isAsset()).isEqualTo(classification == AccountClassification.ASSET);
        assertThat(type.isLiability()).isEqualTo(classification == AccountClassification.LIABILITY);
    }
}
