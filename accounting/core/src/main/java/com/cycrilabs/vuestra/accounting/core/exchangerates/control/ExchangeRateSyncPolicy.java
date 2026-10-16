package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.accounting.core.exchangerates.entity.ExchangeRate;

/**
 * Conflict policy of the synchronization: manually maintained rates win, also those of the inverse
 * pair. A synchronized rate is created if the pair has no rate at the date and updated only if it
 * was synchronized before and its value changed, so that repeated runs change nothing.
 */
public final class ExchangeRateSyncPolicy {
    public enum Decision {
        CREATE,
        UPDATE,
        /**
         * The existing rate or the rate of the inverse pair is {@link ExchangeRateSource#MANUAL}
         * and is kept.
         */
        KEEP_MANUAL,
        UNCHANGED
    }

    private ExchangeRateSyncPolicy() {
    }

    /**
     * Decides how a rate retrieved from the provider is applied.
     *
     * @param existing the rate of the pair at the date; {@code null} if there is none
     * @param inverse the rate of the inverse pair at the date; {@code null} if there is none
     * @param rate the retrieved rate, {@link #normalize normalized}
     */
    public static Decision decide(final ExchangeRate existing, final ExchangeRate inverse,
            final BigDecimal rate) {
        if (inverse != null && inverse.getSource() == ExchangeRateSource.MANUAL) {
            return Decision.KEEP_MANUAL;
        }
        if (existing == null) {
            return Decision.CREATE;
        }
        if (existing.getSource() != ExchangeRateSource.SYNCHRONIZED) {
            return Decision.KEEP_MANUAL;
        }
        return existing.getRate().compareTo(rate) == 0 ? Decision.UNCHANGED : Decision.UPDATE;
    }

    /**
     * Rounds the rate half-even to the decimal places it is stored with, so that a rate with more
     * places is not updated again by every run.
     */
    public static BigDecimal normalize(final BigDecimal rate) {
        return rate.scale() > ExchangeRate.RATE_SCALE
               ? rate.setScale(ExchangeRate.RATE_SCALE, RoundingMode.HALF_EVEN)
               : rate;
    }
}
