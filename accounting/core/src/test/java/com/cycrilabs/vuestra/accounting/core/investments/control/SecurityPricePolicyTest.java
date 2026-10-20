package com.cycrilabs.vuestra.accounting.core.investments.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.accounting.core.investments.control.SecurityPricePolicy.Decision;
import com.cycrilabs.vuestra.accounting.core.investments.entity.SecurityPrice;

class SecurityPricePolicyTest {
    private static final Instant MORNING = Instant.parse("2026-10-05T08:00:00Z");
    private static final Instant EVENING = Instant.parse("2026-10-05T17:30:00Z");

    private static SecurityPrice existing(final String source, final Instant priceTime) {
        final SecurityPrice existing = new SecurityPrice();
        existing.setSource(source);
        existing.setPriceTime(priceTime);
        return existing;
    }

    @Test
    void createsMissingPrices() {
        assertThat(SecurityPricePolicy.decide(null, EVENING)).isEqualTo(Decision.CREATE);
    }

    @Test
    void neverOverwritesManualPrices() {
        assertThat(SecurityPricePolicy.decide(existing(SecurityPriceDTO.MANUAL_SOURCE, null),
                EVENING)).isEqualTo(Decision.KEEP_MANUAL);
    }

    @Test
    void replacesOlderProviderPrices() {
        assertThat(SecurityPricePolicy.decide(existing("yfinance", MORNING), EVENING))
                .isEqualTo(Decision.REPLACE);
        // the newer price of another provider replaces the older one as well
        assertThat(SecurityPricePolicy.decide(existing("other", MORNING), EVENING))
                .isEqualTo(Decision.REPLACE);
    }

    @Test
    void keepsProviderPricesThatAreNotOlder() {
        assertThat(SecurityPricePolicy.decide(existing("yfinance", EVENING), MORNING))
                .isEqualTo(Decision.KEEP_NEWER);
        assertThat(SecurityPricePolicy.decide(existing("yfinance", EVENING), EVENING))
                .isEqualTo(Decision.KEEP_NEWER);
    }
}
