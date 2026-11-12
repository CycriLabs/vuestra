package com.cycrilabs.vuestra.accounting.core.earnings.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsDataUnavailableException;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.integrations.earnings.api.boundary.EarningsDataProvider;
import com.cycrilabs.vuestra.integrations.earnings.api.entity.EarningsEvent;
import com.cycrilabs.vuestra.integrations.shared.entity.InstrumentIdentity;

class EarningsProvidersTest {
    private final InMemoryEarningsDataProvider provider = new InMemoryEarningsDataProvider();

    private Stream<EarningsDataProvider> providers() {
        return Stream.of(new OtherProvider(), provider);
    }

    @Test
    void selectsTheProviderOfTheConfiguredId() {
        assertThat(EarningsProviders.select(InMemoryEarningsDataProvider.ID, providers()))
                .containsSame(provider);
    }

    @Test
    void selectsNoProviderIfEarningsDataIsDisabled() {
        assertThat(EarningsProviders.select(EarningsProviders.NONE, providers())).isEmpty();
    }

    @Test
    void treatsAnUnavailableProviderAsDisabled() {
        provider.available = false;

        assertThat(EarningsProviders.select(InMemoryEarningsDataProvider.ID, providers()))
                .isEmpty();
    }

    @Test
    void rejectsAnUnknownProvider() {
        assertThatThrownBy(() -> EarningsProviders.select("unknown", providers()))
                .isInstanceOf(EarningsDataUnavailableException.class)
                .hasMessage("Unknown earnings data provider unknown");
    }

    @Test
    void inMemoryProviderAnswersTheEventsAnnouncedSinceTheGivenDay() {
        final EarningsEvent old = InMemoryEarningsDataProvider.event(
                LocalDate.of(2025, 9, 30), LocalDate.of(2025, 10, 22), "2.45", "2.65");
        final EarningsEvent upcoming = InMemoryEarningsDataProvider.event(
                LocalDate.of(2026, 12, 31), LocalDate.of(2027, 1, 27), "4.31", null);
        provider.add("IBM", old).add("IBM", upcoming);

        final List<EarningsEvent> result = provider.earnings(
                new InstrumentIdentity("IBM", "XNYS", null), LocalDate.of(2026, 1, 1));

        assertThat(result).containsExactly(upcoming);
        assertThat(provider.requests).hasSize(1);
    }

    @Test
    void labelsTheFiscalPeriodIfYearAndQuarterAreKnown() {
        final EarningsEventDTO event = InMemoryEarningsDataProvider.dto(
                LocalDate.of(2026, 9, 30), LocalDate.of(2026, 10, 21), "2.88", "2.95");

        assertThat(event.fiscalPeriod()).isNull();
        event.setFiscalYear(2026);
        assertThat(event.fiscalPeriod()).isNull();
        event.setFiscalQuarter(3);
        assertThat(event.fiscalPeriod()).isEqualTo("Q3 2026");
    }

    private static class OtherProvider implements EarningsDataProvider {
        @Override
        public String id() {
            return "other";
        }

        @Override
        public List<EarningsEvent> earnings(final InstrumentIdentity identity,
                final LocalDate since) {
            return List.of();
        }
    }
}
