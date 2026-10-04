package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountType;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;

class TransferKindResolverTest {
    @ParameterizedTest
    @CsvSource({
            "DEPOSITORY,      FUNDS_MOVEMENT",
            "INVESTMENT,      FUNDS_MOVEMENT",
            "CRYPTO,          FUNDS_MOVEMENT",
            "PROPERTY,        FUNDS_MOVEMENT",
            "VEHICLE,         FUNDS_MOVEMENT",
            "OTHER_ASSET,     FUNDS_MOVEMENT",
            "CREDIT_CARD,     CC_PAYMENT",
            "OTHER_LIABILITY, CC_PAYMENT",
            "LOAN,            LOAN_PAYMENT",
    })
    void resolvesOutflowKindByDestination(final AccountType destination,
            final TransactionKind kind) {
        assertThat(TransferKindResolver.resolveOutflowKind(destination)).isEqualTo(kind);
    }
}
