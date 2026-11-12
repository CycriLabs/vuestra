package com.cycrilabs.vuestra.accounting.core.dividends.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.integrations.dividends.api.boundary.DividendDataProvider;
import com.cycrilabs.vuestra.integrations.dividends.api.entity.DividendEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

class DividendProvidersTest {
    private final InMemoryDividendDataProvider provider = new InMemoryDividendDataProvider();

    private Stream<DividendDataProvider> providers() {
        return Stream.of(new OtherProvider(), provider);
    }

    @Test
    void selectsTheProviderOfTheConfiguredId() {
        assertThat(DividendProviders.select(InMemoryDividendDataProvider.ID, providers()))
                .containsSame(provider);
    }

    @Test
    void selectsNoProviderIfDividendDataIsDisabled() {
        assertThat(DividendProviders.select(DividendProviders.NONE, providers())).isEmpty();
    }

    @Test
    void treatsAnUnavailableProviderAsDisabled() {
        provider.available = false;

        assertThat(DividendProviders.select(InMemoryDividendDataProvider.ID, providers()))
                .isEmpty();
    }

    @Test
    void rejectsAnUnknownProvider() {
        assertThatThrownBy(() -> DividendProviders.select("unknown", providers()))
                .isInstanceOf(DividendDataUnavailableException.class)
                .hasMessage("Unknown dividend data provider unknown");
    }

    @Test
    void inMemoryProviderAnswersTheEventsSinceTheGivenDay() {
        final DividendEvent old = InMemoryDividendDataProvider.event(
                LocalDate.of(2025, 5, 8), LocalDate.of(2025, 5, 12), "13.80",
                DividendStatus.PAID);
        final DividendEvent recent = InMemoryDividendDataProvider.event(
                LocalDate.of(2026, 5, 7), LocalDate.of(2026, 5, 11), "15.40",
                DividendStatus.PAID);
        provider.add("ALV", old).add("ALV", recent);

        final List<DividendEvent> result = provider.dividends(
                new InstrumentIdentity("ALV", "XETR", null), LocalDate.of(2026, 1, 1));

        assertThat(result).containsExactly(recent);
        assertThat(provider.requests).hasSize(1);
    }

    @Test
    void expectedPaymentDateFallsBackToTheExDate() {
        final DividendEventDTO event = InMemoryDividendDataProvider.dto(
                LocalDate.of(2026, 5, 7), null, "15.40", DividendStatus.ANNOUNCED);

        assertThat(event.expectedPaymentDate()).isEqualTo(LocalDate.of(2026, 5, 7));
        event.setPaymentDate(LocalDate.of(2026, 5, 11));
        assertThat(event.expectedPaymentDate()).isEqualTo(LocalDate.of(2026, 5, 11));
    }

    private static class OtherProvider implements DividendDataProvider {
        @Override
        public String id() {
            return "other";
        }

        @Override
        public List<DividendEvent> dividends(final InstrumentIdentity identity,
                final LocalDate since) {
            return List.of();
        }
    }
}
