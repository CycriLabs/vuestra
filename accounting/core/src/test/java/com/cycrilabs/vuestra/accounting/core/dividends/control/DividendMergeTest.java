package com.cycrilabs.vuestra.accounting.core.dividends.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.SecurityDividend;

class DividendMergeTest {
    private static final LocalDate EX_DATE = LocalDate.of(2026, 11, 10);
    private static final LocalDate PAYMENT_DATE = LocalDate.of(2026, 12, 10);
    private static final Instant EARLIER = Instant.parse("2026-10-22T05:00:00Z");
    private static final Instant NOW = Instant.parse("2026-12-11T05:00:00Z");

    private static SecurityDividend stored(final DividendStatus status) {
        final SecurityDividend stored = new SecurityDividend();
        stored.setExDate(EX_DATE);
        stored.setDeclarationDate(LocalDate.of(2026, 10, 21));
        stored.setPaymentDate(PAYMENT_DATE);
        stored.setAmountPerShare(new BigDecimal("1.690000"));
        stored.setCurrency("USD");
        stored.setStatus(status);
        stored.setProvider("old");
        stored.setRetrievedAt(EARLIER);
        return stored;
    }

    private static DividendEventDTO event(final String amount, final DividendStatus status) {
        final DividendEventDTO event = new DividendEventDTO();
        event.setExDate(EX_DATE);
        event.setPaymentDate(PAYMENT_DATE);
        event.setAmountPerShare(new BigDecimal(amount));
        event.setStatus(status);
        return event;
    }

    @Test
    void replacesAnAnnouncedEventByItsPaidVersion() {
        final SecurityDividend stored = stored(DividendStatus.ANNOUNCED);

        final DividendMerge.Result result = DividendMerge.apply(
                event("1.69", DividendStatus.PAID), stored, "fake", NOW);

        assertThat(result).isEqualTo(DividendMerge.Result.UPDATED);
        assertThat(stored.getStatus()).isEqualTo(DividendStatus.PAID);
        assertThat(stored.getProvider()).isEqualTo("fake");
        assertThat(stored.getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void neverTurnsAPaidEventBackIntoAnAnnouncedOne() {
        final SecurityDividend stored = stored(DividendStatus.PAID);

        final DividendMerge.Result result = DividendMerge.apply(
                event("1.69", DividendStatus.ANNOUNCED), stored, "fake", NOW);

        assertThat(result).isEqualTo(DividendMerge.Result.UNCHANGED);
        assertThat(stored.getStatus()).isEqualTo(DividendStatus.PAID);
        assertThat(stored.getRetrievedAt()).isEqualTo(NOW);
    }

    @Test
    void takesOverCorrectedAmountsAndDates() {
        final SecurityDividend stored = stored(DividendStatus.ANNOUNCED);
        final DividendEventDTO event = event("1.72", DividendStatus.ANNOUNCED);
        event.setPaymentDate(PAYMENT_DATE.plusDays(1));
        event.setRecordDate(EX_DATE);

        final DividendMerge.Result result = DividendMerge.apply(event, stored, "fake", NOW);

        assertThat(result).isEqualTo(DividendMerge.Result.UPDATED);
        assertThat(stored.getAmountPerShare()).isEqualByComparingTo("1.72");
        assertThat(stored.getPaymentDate()).isEqualTo(PAYMENT_DATE.plusDays(1));
        assertThat(stored.getRecordDate()).isEqualTo(EX_DATE);
    }

    @Test
    void keepsDatesAndTheCurrencyTheProviderNoLongerTells() {
        final SecurityDividend stored = stored(DividendStatus.PAID);
        final DividendEventDTO event = event("1.69", DividendStatus.PAID);
        event.setPaymentDate(null);

        final DividendMerge.Result result = DividendMerge.apply(event, stored, "fake", NOW);

        assertThat(result).isEqualTo(DividendMerge.Result.UNCHANGED);
        assertThat(stored.getPaymentDate()).isEqualTo(PAYMENT_DATE);
        assertThat(stored.getDeclarationDate()).isEqualTo(LocalDate.of(2026, 10, 21));
        assertThat(stored.getCurrency()).isEqualTo("USD");
    }

    @Test
    void comparesAmountsByValue() {
        final SecurityDividend stored = stored(DividendStatus.PAID);

        assertThat(DividendMerge.apply(event("1.6900", DividendStatus.PAID), stored, "fake",
                NOW)).isEqualTo(DividendMerge.Result.UNCHANGED);
    }

    @Test
    void fillsANewEvent() {
        final SecurityDividend created = new SecurityDividend();
        created.setExDate(EX_DATE);
        created.setCurrency("EUR");
        final DividendEventDTO event = event("13.80", DividendStatus.PAID);
        event.setDeclarationDate(LocalDate.of(2026, 3, 1));

        DividendMerge.apply(event, created, "fake", NOW);

        assertThat(created.getAmountPerShare()).isEqualByComparingTo("13.80");
        assertThat(created.getDeclarationDate()).isEqualTo(LocalDate.of(2026, 3, 1));
        assertThat(created.getPaymentDate()).isEqualTo(PAYMENT_DATE);
        assertThat(created.getCurrency()).isEqualTo("EUR");
        assertThat(created.getStatus()).isEqualTo(DividendStatus.PAID);
        assertThat(created.getProvider()).isEqualTo("fake");
    }
}
