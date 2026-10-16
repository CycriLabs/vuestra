package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateSyncPolicy.Decision;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;

class ExchangeRateSyncPolicyTest {
    private static ExchangeRate existing(final ExchangeRateSource source, final String rate) {
        final ExchangeRate existing = new ExchangeRate();
        existing.setSource(source);
        existing.setRate(new BigDecimal(rate));
        return existing;
    }

    @Test
    void createsMissingRates() {
        assertThat(ExchangeRateSyncPolicy.decide(null, null, new BigDecimal("1.1208")))
                .isEqualTo(Decision.CREATE);
    }

    @Test
    void neverOverwritesManualRates() {
        assertThat(ExchangeRateSyncPolicy.decide(existing(ExchangeRateSource.MANUAL, "1.10"),
                null, new BigDecimal("1.1208"))).isEqualTo(Decision.KEEP_MANUAL);
        assertThat(ExchangeRateSyncPolicy.decide(existing(ExchangeRateSource.MANUAL, "1.1208"),
                null, new BigDecimal("1.1208"))).isEqualTo(Decision.KEEP_MANUAL);
    }

    @Test
    void neverOverridesManualRatesOfTheInversePair() {
        final ExchangeRate manualInverse = existing(ExchangeRateSource.MANUAL, "0.90");

        assertThat(ExchangeRateSyncPolicy.decide(null, manualInverse, new BigDecimal("1.1208")))
                .isEqualTo(Decision.KEEP_MANUAL);
        assertThat(ExchangeRateSyncPolicy.decide(
                existing(ExchangeRateSource.SYNCHRONIZED, "1.1200"), manualInverse,
                new BigDecimal("1.1208"))).isEqualTo(Decision.KEEP_MANUAL);
    }

    @Test
    void ignoresSynchronizedRatesOfTheInversePair() {
        assertThat(ExchangeRateSyncPolicy.decide(null,
                existing(ExchangeRateSource.SYNCHRONIZED, "0.90"), new BigDecimal("1.1208")))
                .isEqualTo(Decision.CREATE);
    }

    @Test
    void updatesSynchronizedRatesOnlyIfTheirValueChanged() {
        assertThat(ExchangeRateSyncPolicy.decide(
                existing(ExchangeRateSource.SYNCHRONIZED, "1.1200"), null,
                new BigDecimal("1.1208"))).isEqualTo(Decision.UPDATE);
        // the stored rate has another scale than the retrieved one
        assertThat(ExchangeRateSyncPolicy.decide(
                existing(ExchangeRateSource.SYNCHRONIZED, "1.1208000000"), null,
                new BigDecimal("1.1208"))).isEqualTo(Decision.UNCHANGED);
    }

    @Test
    void roundsRatesToTheStoredScale() {
        assertThat(ExchangeRateSyncPolicy.normalize(new BigDecimal("0.123456789012345")))
                .isEqualByComparingTo("0.1234567890");
        assertThat(ExchangeRateSyncPolicy.normalize(new BigDecimal("1.1208")))
                .isEqualTo(new BigDecimal("1.1208"));
    }

    @Test
    void repeatedRunsWithARoundedRateChangeNothing() {
        final BigDecimal retrieved =
                ExchangeRateSyncPolicy.normalize(new BigDecimal("0.123456789012345"));
        final ExchangeRate stored = existing(ExchangeRateSource.SYNCHRONIZED, "0.1234567890");

        assertThat(ExchangeRateSyncPolicy.decide(stored, null, retrieved))
                .isEqualTo(Decision.UNCHANGED);
    }
}
