package com.cycrilabs.vuestra.accounting.core.investments.control;

import java.time.Instant;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;

/**
 * Conflict policy of provider prices: a manual price of the same day wins; a provider price of
 * the same day is replaced only by a newer one, so that repeated or delayed retrievals do not
 * replace a price with an older quote. A manual price always replaces the price of its day.
 */
public final class SecurityPricePolicy {
    public enum Decision {
        CREATE,
        REPLACE,
        /**
         * The existing price is {@link SecurityPriceDTO#MANUAL_SOURCE manual} and is kept.
         */
        KEEP_MANUAL,
        /**
         * The existing provider price is not older and is kept.
         */
        KEEP_NEWER
    }

    private SecurityPricePolicy() {
    }

    /**
     * Decides how a provider price is applied.
     *
     * @param existing the price of the security at the day; {@code null} if there is none
     * @param priceTime the time the provider quoted the price at
     */
    public static Decision decide(final SecurityPrice existing, final Instant priceTime) {
        if (existing == null) {
            return Decision.CREATE;
        }
        if (SecurityPriceDTO.MANUAL_SOURCE.equals(existing.getSource())) {
            return Decision.KEEP_MANUAL;
        }
        return existing.getPriceTime() == null || priceTime.isAfter(existing.getPriceTime())
               ? Decision.REPLACE
               : Decision.KEEP_NEWER;
    }
}
