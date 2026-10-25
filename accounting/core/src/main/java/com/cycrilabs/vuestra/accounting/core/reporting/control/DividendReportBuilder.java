package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Year;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.reporting.boundary.ReportsRepository;

/**
 * Loads the data of a dividend report and calculates it with the
 * {@link DividendReportCalculator}; called within a transaction.
 */
@ApplicationScoped
public class DividendReportBuilder {
    private final ReportsRepository repository;
    private final ExchangeRatesRepository exchangeRatesRepository;
    private final Clock clock;

    @Inject
    public DividendReportBuilder(final ReportsRepository repository,
            final ExchangeRatesRepository exchangeRatesRepository) {
        this(repository, exchangeRatesRepository, Clock.systemDefaultZone());
    }

    DividendReportBuilder(final ReportsRepository repository,
            final ExchangeRatesRepository exchangeRatesRepository, final Clock clock) {
        this.repository = repository;
        this.exchangeRatesRepository = exchangeRatesRepository;
        this.clock = clock;
    }

    /**
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if an amount cannot be converted to the currency
     */
    public DividendReportDTO build(final int year, final String currency) {
        final LocalDate today = LocalDate.now(clock);
        final DividendReportCalculator.Input.InputBuilder input =
                DividendReportCalculator.Input.builder()
                        .year(year)
                        .today(today)
                        .currency(currency)
                        .firstDataDate(repository.findEarliestFinalTradeDate().orElse(null))
                        .converter(exchangeRatesRepository.loadConverter());
        final Year reportYear = Year.of(year);
        repository.findFinalDividends(reportYear.atDay(1), reportYear.atMonth(12).atEndOfMonth())
                .stream()
                .filter(trade -> !trade.isExcluded())
                .map(DividendReportBuilder::toReceived)
                .forEach(input::received);
        return DividendReportCalculator.calculate(input.build());
    }

    static DividendReportCalculator.ReportSecurity toSecurity(final Security security) {
        return new DividendReportCalculator.ReportSecurity(security.getId(),
                security.getTicker(), security.getName(), security.getCurrency());
    }

    private static DividendReportCalculator.ReceivedDividend toReceived(final Trade trade) {
        return new DividendReportCalculator.ReceivedDividend(toSecurity(trade.getSecurity()),
                trade.getDate(), trade.getQty(), trade.getPrice(), trade.getAmount(),
                trade.getValue(), trade.getCurrency());
    }
}
