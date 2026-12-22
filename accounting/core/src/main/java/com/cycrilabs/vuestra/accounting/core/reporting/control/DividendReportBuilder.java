package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;
import java.util.UUID;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.core.dividends.boundary.DividendsRepository;
import com.cycrilabs.vuestra.accounting.core.dividends.control.DividendsConfig;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.SecurityDividend;
import com.cycrilabs.vuestra.accounting.core.exchangerates.boundary.ExchangeRatesRepository;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.reporting.boundary.ReportsRepository;

/**
 * Loads the data of a dividend report and calculates it with the
 * {@link DividendReportCalculator}; called within a transaction. Only stored data is read, the
 * dividend data provider is never called.
 */
@ApplicationScoped
public class DividendReportBuilder {
    private final ReportsRepository repository;
    private final ExchangeRatesRepository exchangeRatesRepository;
    private final DividendsRepository dividendsRepository;
    private final DividendsConfig config;
    private final Clock clock;

    @Inject
    public DividendReportBuilder(final ReportsRepository repository,
            final ExchangeRatesRepository exchangeRatesRepository,
            final DividendsRepository dividendsRepository, final DividendsConfig config) {
        this(repository, exchangeRatesRepository, dividendsRepository, config,
                Clock.systemDefaultZone());
    }

    DividendReportBuilder(final ReportsRepository repository,
            final ExchangeRatesRepository exchangeRatesRepository,
            final DividendsRepository dividendsRepository, final DividendsConfig config,
            final Clock clock) {
        this.repository = repository;
        this.exchangeRatesRepository = exchangeRatesRepository;
        this.dividendsRepository = dividendsRepository;
        this.config = config;
        this.clock = clock;
    }

    /**
     * @param accountIds the accounts to count
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if an amount cannot be converted to the currency
     */
    public DividendReportDTO build(final Collection<UUID> accountIds, final int year,
            final String currency) {
        final LocalDate today = LocalDate.now(clock);
        final DividendReportCalculator.Input.InputBuilder input =
                DividendReportCalculator.Input.builder()
                        .year(year)
                        .today(today)
                        .currency(currency)
                        .firstDataDate(repository.findEarliestFinalTradeDate(accountIds)
                                .orElse(null))
                        .forecastYears(config.forecastYears())
                        .matchDays(config.matchDays())
                        .lastSyncAt(dividendsRepository.findLastSyncSuccess()
                                .map(instant -> LocalDateTime.ofInstant(instant, clock.getZone()))
                                .orElse(null))
                        .converter(exchangeRatesRepository.loadConverter());

        // the year of the report plus the forecast period with the year before for the net
        // ratio and the matching of booked dividends
        final LocalDate horizon = Year.of(today.getYear() + config.forecastYears())
                .atMonth(12).atEndOfMonth();
        final LocalDate start = min(Year.of(year).atDay(1),
                today.minusYears(1).minusDays(config.matchDays()));
        final LocalDate end = max(Year.of(year).atMonth(12).atEndOfMonth(),
                horizon.plusDays(config.matchDays()));
        repository.findFinalDividends(accountIds, start, end)
                .stream()
                .filter(trade -> !trade.isExcluded())
                .map(DividendReportBuilder::toReceived)
                .forEach(input::received);

        final List<DividendReportCalculator.Position> positions = positions(accountIds);
        positions.forEach(input::position);
        final List<UUID> heldIds = positions.stream()
                .filter(position -> position.quantityAt(today).signum() > 0)
                .map(position -> position.security().id())
                .toList();
        dividendsRepository.findDividends(heldIds)
                .stream()
                .map(DividendReportBuilder::toStored)
                .forEach(input::dividend);
        return DividendReportCalculator.calculate(input.build());
    }

    /**
     * The positions of all securities ever traded, summed over the accounts.
     */
    private List<DividendReportCalculator.Position> positions(
            final Collection<UUID> accountIds) {
        final Map<UUID, DividendReportCalculator.ReportSecurity> securities =
                new LinkedHashMap<>();
        final Map<UUID, NavigableMap<LocalDate, BigDecimal>> quantities = new LinkedHashMap<>();
        for (final Trade trade : repository.findFinalPositionTrades(accountIds)) {
            final UUID securityId = trade.getSecurity().getId();
            securities.computeIfAbsent(securityId, id -> toSecurity(trade.getSecurity()));
            final NavigableMap<LocalDate, BigDecimal> series =
                    quantities.computeIfAbsent(securityId, id -> new TreeMap<>());
            final Map.Entry<LocalDate, BigDecimal> last = series.lastEntry();
            series.put(trade.getDate(), (last == null ? BigDecimal.ZERO : last.getValue())
                    .add(trade.positionChange()));
        }
        return securities.values()
                .stream()
                .map(security -> new DividendReportCalculator.Position(security,
                        quantities.get(security.id())))
                .toList();
    }

    private static DividendReportCalculator.ReportSecurity toSecurity(final Security security) {
        return new DividendReportCalculator.ReportSecurity(security.getId(),
                security.getTicker(), security.getName(), security.getCurrency());
    }

    private static DividendReportCalculator.ReceivedDividend toReceived(final Trade trade) {
        return new DividendReportCalculator.ReceivedDividend(toSecurity(trade.getSecurity()),
                trade.getDate(), trade.getQty(), trade.getPrice(), trade.getAmount(),
                trade.getValue(), trade.getCurrency());
    }

    private static DividendReportCalculator.StoredDividend toStored(
            final SecurityDividend dividend) {
        return new DividendReportCalculator.StoredDividend(dividend.getSecurity().getId(),
                dividend.getExDate(), dividend.getPaymentDate(), dividend.getAmountPerShare(),
                dividend.getCurrency());
    }

    private static LocalDate min(final LocalDate first, final LocalDate second) {
        return first.isBefore(second) ? first : second;
    }

    private static LocalDate max(final LocalDate first, final LocalDate second) {
        return first.isAfter(second) ? first : second;
    }
}
