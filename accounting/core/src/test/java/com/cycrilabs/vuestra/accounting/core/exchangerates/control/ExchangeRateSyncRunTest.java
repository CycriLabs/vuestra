package com.cycrilabs.vuestra.accounting.core.exchangerates.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncDTO;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncStatus;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSyncTrigger;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.SetExchangeRateDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateProvider.Rates;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.ExchangeRateSyncPolicy.Decision;

class ExchangeRateSyncRunTest {
    private static final LocalDate END = LocalDate.of(2026, 10, 16);
    /**
     * Default of {@code max-publication-gap-weekdays}.
     */
    private static final int GAP = 3;
    private static final LocalDateTime STARTED = LocalDateTime.of(2026, 10, 16, 17, 0);
    private static final LocalDateTime FINISHED = STARTED.plusSeconds(3);

    private static ExchangeRateSyncRun run() {
        return run(END.minusDays(7), END);
    }

    private static ExchangeRateSyncRun run(final LocalDate startDate, final LocalDate endDate) {
        final ExchangeRateSyncRun run = new ExchangeRateSyncRun(
                ExchangeRateSyncTrigger.SCHEDULED, "frankfurter", startDate, endDate, STARTED);
        run.currencies("EUR", Set.of("USD", "CHF"));
        return run;
    }

    /**
     * Rates of the base currency EUR to the currencies at the end date, one per currency.
     */
    private static Rates rates(final String... currencies) {
        return new Rates(rateList(currencies), END);
    }

    private static List<SetExchangeRateDTO> rateList(final String... currencies) {
        return Stream.of(currencies).map(currency -> {
            final SetExchangeRateDTO rate = new SetExchangeRateDTO();
            rate.setFromCurrency("EUR");
            rate.setToCurrency(currency);
            rate.setDate(END);
            rate.setRate(BigDecimal.ONE);
            return rate;
        }).toList();
    }

    private static Rates rates(final int count) {
        return new Rates(Stream.iterate(0, i -> i < count, i -> i + 1)
                .map(i -> i % 2 == 0 ? "USD" : "CHF")
                .flatMap(currency -> rateList(currency).stream())
                .toList(), END);
    }

    @Test
    void isRunningUntilFinished() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(rates(2), END, GAP);
        run.record(Decision.CREATE);

        final ExchangeRateSyncDTO running = run.snapshot();

        assertThat(running.getStatus()).isEqualTo(ExchangeRateSyncStatus.RUNNING);
        assertThat(running.getCreated()).isEqualTo(1);
        assertThat(running.getFinishedAt()).isNull();
        assertThat(running.getCurrencies()).containsExactly("CHF", "USD");
    }

    @Test
    void countsEveryRetrievedRateOnce() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(rates(5), END, GAP);
        run.record(Decision.CREATE);
        run.record(Decision.UPDATE);
        run.record(Decision.KEEP_MANUAL);
        run.record(Decision.UNCHANGED);
        run.record(Decision.CREATE);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
        assertThat(result.getRetrieved()).isEqualTo(5);
        assertThat(result.getCreated()).isEqualTo(2);
        assertThat(result.getUpdated()).isEqualTo(1);
        assertThat(result.getSkipped()).isEqualTo(2);
        assertThat(result.getFailed()).isZero();
        assertThat(result.getErrors()).isEmpty();
        assertThat(result.getTrigger()).isEqualTo(ExchangeRateSyncTrigger.SCHEDULED);
        assertThat(result.getProvider()).isEqualTo("frankfurter");
        assertThat(result.getBaseCurrency()).isEqualTo("EUR");
        assertThat(result.getStartDate()).isEqualTo(END.minusDays(7));
        assertThat(result.getEndDate()).isEqualTo(END);
        assertThat(result.getStartedAt()).isEqualTo(STARTED);
        assertThat(result.getFinishedAt()).isEqualTo(FINISHED);
    }

    @Test
    void completesWithErrorsIfSomeRatesFailed() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(rates(2), END, GAP);
        run.record(Decision.CREATE);
        run.fail("EUR/USD on 2026-10-16: rate must be greater than 0");

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.COMPLETED_WITH_ERRORS);
        assertThat(result.getFailed()).isEqualTo(1);
        assertThat(result.getErrors()).containsExactly(
                "EUR/USD on 2026-10-16: rate must be greater than 0");
    }

    @Test
    void failsIfNoRateCouldBeProcessed() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(rates(2), END, GAP);
        run.fail("EUR/CHF on 2026-10-16: could not be saved");
        run.fail("EUR/USD on 2026-10-16: could not be saved");

        assertThat(run.finish(FINISHED).getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
    }

    @Test
    void failsIfAborted() {
        final ExchangeRateSyncRun run = run();
        run.abort("The exchange-rate server is not reachable");

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
        assertThat(result.getErrors()).containsExactly(
                "The exchange-rate server is not reachable");
        assertThat(result.getFinishedAt()).isEqualTo(FINISHED);
    }

    @Test
    void failsWithoutRatesForARangeWithAWeekday() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(new Rates(List.of(), null), END, GAP);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
        assertThat(result.getRetrieved()).isZero();
        assertThat(result.getErrors()).singleElement().asString()
                .contains("EUR", "[CHF, USD]", "2026-10-09", "2026-10-16", "frankfurter",
                        "server URL");
    }

    @Test
    void completesWithErrorsIfSomeCurrenciesHaveNoRates() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(rates("USD"), END, GAP);
        run.record(Decision.CREATE);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.COMPLETED_WITH_ERRORS);
        assertThat(result.getFailed()).isZero();
        assertThat(result.getErrors()).singleElement().asString()
                .contains("EUR to CHF", "2026-10-09", "2026-10-16");
    }

    @Test
    void succeedsWithoutRatesForAWeekend() {
        final ExchangeRateSyncRun run = run(LocalDate.of(2026, 10, 17), LocalDate.of(2026, 10, 18));
        run.retrieved(new Rates(List.of(), null), END, GAP);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
        assertThat(result.getRetrieved()).isZero();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void succeedsWithoutRatesForHolidays() {
        // Good Friday to Easter Monday; the latest published rates are of the Thursday before
        final ExchangeRateSyncRun run = run(LocalDate.of(2026, 4, 3), LocalDate.of(2026, 4, 6));
        run.retrieved(new Rates(List.of(), LocalDate.of(2026, 4, 2)), END, GAP);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
        assertThat(result.getRetrieved()).isZero();
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void succeedsWithoutRatesForTodayBeforeThePublication() {
        final ExchangeRateSyncRun run = run(END, END);
        run.retrieved(new Rates(List.of(), END.minusDays(1)), END, GAP);

        assertThat(run.finish(FINISHED).getStatus())
                .isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
    }

    @Test
    void failsIfTheDataOfTheProviderIsStale() {
        // the provider stopped importing at the end of September
        final ExchangeRateSyncRun run = run();
        run.retrieved(new Rates(List.of(), LocalDate.of(2026, 9, 30)), END, GAP);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
        assertThat(result.getErrors()).singleElement().asString()
                .contains("frankfurter", "stale", "latest available date is 2026-09-30",
                        "3 weekdays before 2026-10-16");
    }

    @Test
    void failsIfTheDataOfTheProviderIsStaleAlthoughOlderRatesWereReturned() {
        final ExchangeRateSyncRun run = run(LocalDate.of(2026, 9, 1), END);
        run.retrieved(new Rates(rateList("USD", "CHF"), LocalDate.of(2026, 10, 9)), END, GAP);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
        assertThat(result.getErrors()).singleElement().asString()
                .contains("latest available date is 2026-10-09");
    }

    @Test
    void trustsAHolidayGapWithinTheBound() {
        // Tuesday after Easter before the publication: Good Friday, Easter Monday and today
        // have no rates yet, three weekdays after the latest published Thursday
        final LocalDate today = LocalDate.of(2026, 4, 7);
        final ExchangeRateSyncRun run = run(LocalDate.of(2026, 4, 3), today);
        run.retrieved(new Rates(List.of(), LocalDate.of(2026, 4, 2)), today, GAP);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
        assertThat(result.getErrors()).isEmpty();
    }

    @Test
    void failsIfTheGapExceedsTheBound() {
        final LocalDate today = LocalDate.of(2026, 4, 8);
        final ExchangeRateSyncRun run = run(LocalDate.of(2026, 4, 3), today);
        run.retrieved(new Rates(List.of(), LocalDate.of(2026, 4, 2)), today, GAP);

        assertThat(run.finish(FINISHED).getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
    }

    @Test
    void usesTheConfiguredBound() {
        final ExchangeRateSyncRun run = run(END, END);
        run.retrieved(new Rates(List.of(), END.minusDays(1)), END, 0);

        assertThat(run.finish(FINISHED).getStatus()).isEqualTo(ExchangeRateSyncStatus.FAILED);
    }

    @Test
    void measuresTheGapUpToTheEarlierOfRangeEndAndToday() {
        // the range ends after today: the latest date is compared with today
        final ExchangeRateSyncRun run = run(END.minusDays(7), END.plusDays(7));
        run.retrieved(new Rates(rateList("USD", "CHF"), END), END, GAP);

        assertThat(run.finish(FINISHED).getStatus())
                .isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
    }

    @Test
    void countsWeekdays() {
        // Friday 2026-10-16 to Monday 2026-10-19
        assertThat(ExchangeRateSyncRun.weekdaysAfter(END, END.plusDays(3))).isEqualTo(1);
        assertThat(ExchangeRateSyncRun.weekdaysAfter(END, END)).isZero();
        assertThat(ExchangeRateSyncRun.weekdaysAfter(END, END.minusDays(1))).isZero();
        assertThat(ExchangeRateSyncRun.weekdaysAfter(END.minusDays(7), END)).isEqualTo(5);
    }

    @Test
    void checksTheCurrenciesOnlyUpToTheLatestPublishedDate() {
        final ExchangeRateSyncRun run = run();
        run.retrieved(new Rates(rateList("USD"), END.minusDays(1)), END, GAP);
        run.record(Decision.CREATE);

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getStatus()).isEqualTo(ExchangeRateSyncStatus.COMPLETED_WITH_ERRORS);
        assertThat(result.getErrors()).singleElement().asString()
                .contains("EUR to CHF from 2026-10-09 to 2026-10-15");
    }

    @Test
    void doesNotRequireEveryCurrencyForAWeekend() {
        final ExchangeRateSyncRun run = run(LocalDate.of(2026, 10, 17), LocalDate.of(2026, 10, 17));
        run.retrieved(rates("USD"), END, GAP);
        run.record(Decision.CREATE);

        assertThat(run.finish(FINISHED).getStatus())
                .isEqualTo(ExchangeRateSyncStatus.SUCCEEDED);
    }

    @Test
    void limitsTheErrorMessages() {
        final ExchangeRateSyncRun run = run();
        final int failures = ExchangeRateSyncRun.MAX_ERRORS + 5;
        run.retrieved(rates(failures + 1), END, GAP);
        run.record(Decision.CREATE);
        for (int i = 0; i < failures; i++) {
            run.fail("failure " + i);
        }

        final ExchangeRateSyncDTO result = run.finish(FINISHED);

        assertThat(result.getFailed()).isEqualTo(failures);
        assertThat(result.getErrors()).hasSize(ExchangeRateSyncRun.MAX_ERRORS);
    }

    @Test
    void snapshotsAreNotChangedByTheRun() {
        final ExchangeRateSyncRun run = run();
        final ExchangeRateSyncDTO before = run.snapshot();

        run.retrieved(rates(2), END, GAP);
        run.fail("failure");

        assertThat(before.getRetrieved()).isZero();
        assertThat(before.getErrors()).isEmpty();
    }
}
