package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NavigableMap;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import lombok.Builder;
import lombok.Singular;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendAmountDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendMonthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendMonthStatus;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendPaymentDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendPaymentType;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendSecurityDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendTotalDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.YearRangeDTO;
import com.cycrilabs.vuestra.accounting.api.shared.entity.Money;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;

/**
 * Calculates the dividend report of a year from the booked dividends, the held securities and
 * their stored dividend events; detached from the database.
 * <p>
 * The forecast covers the securities held today, from today to the end of the year
 * {@code forecastYears} after the current one:
 * <ol>
 * <li>{@code ANNOUNCED}: stored events with a payment date, or ex date if unknown, from today on;
 * paid for the quantity held at the end of the day before the ex date if it has passed, else
 * for today's quantity.</li>
 * <li>{@code ESTIMATED}: the events with an ex date within the last twelve months or announced
 * repeated every year on the same day with the same amount per share, for today's quantity,
 * unless the security has a stored event paid in that month; if two events fall into the same
 * month, the later one is repeated.</li>
 * <li>An expected payment is left out if a dividend of the security is booked within
 * {@code matchDays} of its payment date, so it is not counted twice.</li>
 * </ol>
 * The gross amount is quantity times amount per share, converted with the latest rate; the net
 * amount applies the ratio of net to gross of the dividends of the security booked in the last
 * twelve months, or equals the gross amount without booked dividends.
 */
final class DividendReportCalculator {
    private static final Comparator<DividendPaymentDTO> BY_DATE = Comparator
            .comparing(DividendPaymentDTO::getPaymentDate)
            .thenComparing(DividendPaymentDTO::getTicker,
                    Comparator.nullsLast(Comparator.naturalOrder()));

    /**
     * Security of a dividend report.
     *
     * @param currency the currency of the security
     */
    record ReportSecurity(UUID id, String ticker, String name, String currency) {
    }

    /**
     * Final dividend trade.
     *
     * @param net the amount after taxes and fees in the {@code currency} of the account
     * @param gross the amount before taxes and fees in the {@code currency} of the account
     */
    record ReceivedDividend(ReportSecurity security, LocalDate date, BigDecimal quantity,
                            BigDecimal amountPerShare, BigDecimal net, BigDecimal gross,
                            String currency) {
    }

    /**
     * Quantity of a security over all investment accounts.
     *
     * @param quantities the quantity at the end of every day a trade changed it, from that day
     *         on
     */
    record Position(ReportSecurity security, NavigableMap<LocalDate, BigDecimal> quantities) {
        /**
         * The quantity held at the end of the day.
         */
        BigDecimal quantityAt(final LocalDate date) {
            final Map.Entry<LocalDate, BigDecimal> entry = quantities.floorEntry(date);
            return entry == null ? BigDecimal.ZERO : entry.getValue();
        }
    }

    /**
     * Stored dividend event of a security.
     *
     * @param amountPerShare the gross amount per share in the {@code currency}
     */
    record StoredDividend(UUID securityId, LocalDate exDate, LocalDate paymentDate,
                          BigDecimal amountPerShare, String currency) {
        LocalDate expectedPaymentDate() {
            return paymentDate == null ? exDate : paymentDate;
        }
    }

    /**
     * @param year the year of the report
     * @param today the current day
     * @param currency the currency of the report
     * @param firstDataDate the day of the first holding or dividend of any investment account;
     *         {@code null} without any
     * @param received the final dividend trades of the year and of the forecast period, the
     *         twelve months before today and {@code matchDays} around it included
     * @param positions the positions of the securities that were ever held
     * @param dividends the stored dividend events of the held securities
     * @param forecastYears the number of years after the current one that are forecast
     * @param matchDays the maximum distance of a booked dividend to an expected payment for
     *         which the payment counts as received
     * @param lastSyncAt the latest successful dividend synchronization; {@code null} if never
     */
    @Builder
    record Input(int year, LocalDate today, String currency, LocalDate firstDataDate,
                 @Singular("received") List<ReceivedDividend> received,
                 @Singular List<Position> positions,
                 @Singular List<StoredDividend> dividends,
                 int forecastYears, int matchDays, LocalDateTime lastSyncAt,
                 CurrencyConverter converter) {
    }

    private DividendReportCalculator() {
    }

    /**
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if an amount cannot be converted to the currency of the report
     */
    static DividendReportDTO calculate(final Input input) {
        final List<Position> held = input.positions()
                .stream()
                .filter(position -> position.quantityAt(input.today()).signum() > 0)
                .toList();
        final Set<UUID> withData = input.dividends()
                .stream()
                .map(StoredDividend::securityId)
                .collect(Collectors.toSet());
        final boolean forecastAvailable = held.stream()
                .anyMatch(position -> withData.contains(position.security().id()));

        final DividendReportDTO report = new DividendReportDTO();
        report.setYear(input.year());
        report.setCurrency(input.currency());
        report.setLastSyncAt(input.lastSyncAt());
        if (input.firstDataDate() != null) {
            report.setAvailableYears(new YearRangeDTO(input.firstDataDate().getYear(),
                    input.today().getYear() + (forecastAvailable ? input.forecastYears() : 0)));
        }
        held.stream()
                .map(Position::security)
                .filter(security -> !withData.contains(security.id()))
                .sorted(Comparator.comparing(ReportSecurity::ticker))
                .map(security -> new DividendSecurityDTO(security.id(), security.ticker(),
                        security.name()))
                .forEach(report.getSecuritiesWithoutData()::add);

        final List<DividendPaymentDTO> received = input.received()
                .stream()
                .filter(dividend -> dividend.date().getYear() == input.year())
                .map(dividend -> toPayment(dividend, input))
                .toList();
        final List<DividendPaymentDTO> expected = forecastAvailable
                                                  ? expectedPayments(input, held)
                                                          .stream()
                                                          .filter(payment -> payment
                                                                  .getPaymentDate()
                                                                  .getYear() == input.year())
                                                          .toList()
                                                  : List.of();
        final Map<YearMonth, DividendAmountDTO> receivedByMonth = sumByMonth(received);
        final Map<YearMonth, DividendAmountDTO> expectedByMonth = sumByMonth(expected);

        final YearMonth currentMonth = YearMonth.from(input.today());
        for (int month = 1; month <= 12; month++) {
            final YearMonth yearMonth = YearMonth.of(input.year(), month);
            final DividendMonthDTO dto = new DividendMonthDTO();
            dto.setMonth(yearMonth.toString());
            final DividendAmountDTO receivedAmount =
                    receivedByMonth.getOrDefault(yearMonth, DividendAmountDTO.zero());
            final DividendAmountDTO expectedAmount =
                    expectedByMonth.getOrDefault(yearMonth, DividendAmountDTO.zero());
            if (!isAvailable(yearMonth, input, report.getAvailableYears())) {
                dto.setStatus(DividendMonthStatus.UNAVAILABLE);
            } else if (yearMonth.isBefore(currentMonth) || !forecastAvailable) {
                // without dividend data, the current month only shows what was received
                if (yearMonth.isAfter(currentMonth)) {
                    dto.setStatus(DividendMonthStatus.UNAVAILABLE);
                } else {
                    dto.setStatus(DividendMonthStatus.RECEIVED);
                    dto.setReceived(receivedAmount);
                }
            } else if (yearMonth.equals(currentMonth)) {
                dto.setStatus(DividendMonthStatus.PARTIAL);
                dto.setReceived(receivedAmount);
                dto.setForecast(expectedAmount);
            } else {
                dto.setStatus(DividendMonthStatus.FORECAST);
                // dividends booked ahead, e.g. with a future date
                dto.setReceived(receivedByMonth.get(yearMonth));
                dto.setForecast(expectedAmount);
            }
            report.getMonths().add(dto);
        }
        report.setTotal(total(report.getMonths()));

        final Set<YearMonth> shownMonths = report.getMonths()
                .stream()
                .filter(month -> month.getStatus() != DividendMonthStatus.UNAVAILABLE)
                .map(month -> YearMonth.parse(month.getMonth()))
                .collect(Collectors.toSet());
        final List<DividendPaymentDTO> payments = new ArrayList<>(received);
        expected.stream()
                .filter(payment -> shownMonths.contains(YearMonth.parse(payment.getMonth())))
                .forEach(payments::add);
        payments.sort(BY_DATE);
        report.getPayments().addAll(payments);
        return report;
    }

    private static boolean isAvailable(final YearMonth month, final Input input,
            final YearRangeDTO availableYears) {
        return availableYears != null
                && month.getYear() >= availableYears.getFrom()
                && month.getYear() <= availableYears.getTo()
                && !month.isBefore(YearMonth.from(input.firstDataDate()));
    }

    /**
     * The expected payments of the held securities from today to the end of the forecast.
     */
    private static List<DividendPaymentDTO> expectedPayments(final Input input,
            final List<Position> held) {
        final LocalDate horizon = LocalDate.of(input.today().getYear() + input.forecastYears(),
                12, 31);
        final LocalDate yearAgo = input.today().minusYears(1);
        final Map<UUID, List<StoredDividend>> dividends = input.dividends()
                .stream()
                .collect(Collectors.groupingBy(StoredDividend::securityId));
        final Map<UUID, List<ReceivedDividend>> booked = input.received()
                .stream()
                .collect(Collectors.groupingBy(dividend -> dividend.security().id()));

        final List<DividendPaymentDTO> payments = new ArrayList<>();
        for (final Position position : held) {
            final UUID securityId = position.security().id();
            final List<StoredDividend> events = dividends.getOrDefault(securityId, List.of());
            final List<ReceivedDividend> bookedDividends =
                    booked.getOrDefault(securityId, List.of());
            final BigDecimal ratio = netRatio(bookedDividends, yearAgo, input.today());
            final BigDecimal todaysQuantity = position.quantityAt(input.today());

            for (final StoredDividend event : events) {
                final LocalDate paymentDate = event.expectedPaymentDate();
                if (paymentDate.isBefore(input.today()) || paymentDate.isAfter(horizon)) {
                    continue;
                }
                final BigDecimal quantity = event.exDate().isAfter(input.today())
                                            ? todaysQuantity
                                            : position.quantityAt(event.exDate().minusDays(1));
                addExpected(payments, DividendPaymentType.ANNOUNCED, position, event.exDate(),
                        paymentDate, quantity, event, ratio, bookedDividends, input);
            }

            // months with a stored or an already estimated payment; the latest events are
            // repeated first, so a month repeats the latest amount
            final Set<YearMonth> coveredMonths = new HashSet<>();
            events.forEach(event -> coveredMonths.add(YearMonth.from(event.expectedPaymentDate())));
            final List<StoredDividend> recent = events.stream()
                    .filter(event -> event.exDate().isAfter(yearAgo))
                    .sorted(Comparator.comparing(StoredDividend::exDate).reversed())
                    .toList();
            for (final StoredDividend event : recent) {
                for (int years = 1; ; years++) {
                    final LocalDate paymentDate = event.expectedPaymentDate().plusYears(years);
                    if (paymentDate.isAfter(horizon)) {
                        break;
                    }
                    if (paymentDate.isBefore(input.today())
                            || !coveredMonths.add(YearMonth.from(paymentDate))) {
                        continue;
                    }
                    addExpected(payments, DividendPaymentType.ESTIMATED, position,
                            event.exDate().plusYears(years), paymentDate, todaysQuantity, event,
                            ratio, bookedDividends, input);
                }
            }
        }
        return payments;
    }

    private static void addExpected(final List<DividendPaymentDTO> payments,
            final DividendPaymentType type, final Position position, final LocalDate exDate,
            final LocalDate paymentDate, final BigDecimal quantity, final StoredDividend event,
            final BigDecimal ratio, final List<ReceivedDividend> booked, final Input input) {
        if (quantity.signum() <= 0 || isBooked(booked, paymentDate, input.matchDays())) {
            return;
        }
        final BigDecimal gross = input.converter().convert(
                round(quantity.multiply(event.amountPerShare())), event.currency(),
                input.currency(), input.today());
        final DividendPaymentDTO payment = new DividendPaymentDTO();
        payment.setMonth(YearMonth.from(paymentDate).toString());
        payment.setType(type);
        setSecurity(payment, position.security());
        payment.setSecurityCurrency(event.currency());
        payment.setExDate(exDate);
        payment.setPaymentDate(paymentDate);
        payment.setQuantity(quantity);
        payment.setAmountPerShare(event.amountPerShare());
        payment.setGross(gross);
        payment.setNet(ratio == null ? gross : round(gross.multiply(ratio)));
        payment.setNetEstimated(ratio == null);
        payments.add(payment);
    }

    /**
     * Whether a dividend is booked within {@code matchDays} of the payment date.
     */
    private static boolean isBooked(final List<ReceivedDividend> booked,
            final LocalDate paymentDate, final int matchDays) {
        return booked.stream()
                .anyMatch(dividend -> Math.abs(ChronoUnit.DAYS.between(dividend.date(),
                        paymentDate)) <= matchDays);
    }

    /**
     * The ratio of net to gross of the dividends booked in the last twelve months; {@code null}
     * without any.
     */
    private static BigDecimal netRatio(final List<ReceivedDividend> booked,
            final LocalDate yearAgo, final LocalDate today) {
        BigDecimal net = BigDecimal.ZERO;
        BigDecimal gross = BigDecimal.ZERO;
        for (final ReceivedDividend dividend : booked) {
            if (dividend.date().isAfter(yearAgo) && !dividend.date().isAfter(today)) {
                net = net.add(dividend.net());
                gross = gross.add(dividend.gross());
            }
        }
        return gross.signum() > 0 ? net.divide(gross, MathContext.DECIMAL64) : null;
    }

    private static BigDecimal round(final BigDecimal amount) {
        return amount.setScale(Money.SCALE, RoundingMode.HALF_EVEN);
    }

    private static DividendPaymentDTO toPayment(final ReceivedDividend dividend,
            final Input input) {
        final DividendPaymentDTO payment = new DividendPaymentDTO();
        payment.setMonth(YearMonth.from(dividend.date()).toString());
        payment.setType(DividendPaymentType.RECEIVED);
        setSecurity(payment, dividend.security());
        payment.setPaymentDate(dividend.date());
        payment.setQuantity(dividend.quantity());
        payment.setAmountPerShare(dividend.amountPerShare());
        payment.setNet(input.converter().convert(dividend.net(), dividend.currency(),
                input.currency(), dividend.date()));
        payment.setGross(input.converter().convert(dividend.gross(), dividend.currency(),
                input.currency(), dividend.date()));
        return payment;
    }

    private static void setSecurity(final DividendPaymentDTO payment,
            final ReportSecurity security) {
        payment.setSecurityId(security.id());
        payment.setTicker(security.ticker());
        payment.setName(security.name());
        payment.setSecurityCurrency(security.currency());
    }

    private static Map<YearMonth, DividendAmountDTO> sumByMonth(
            final List<DividendPaymentDTO> payments) {
        final Function<DividendPaymentDTO, YearMonth> month =
                payment -> YearMonth.parse(payment.getMonth());
        final Map<YearMonth, DividendAmountDTO> sums = new TreeMap<>();
        payments.forEach(payment -> sums.merge(month.apply(payment),
                new DividendAmountDTO(payment.getNet(), payment.getGross()),
                DividendAmountDTO::plus));
        return sums;
    }

    /**
     * Sums the months; months without an amount are ignored.
     */
    private static DividendTotalDTO total(final List<DividendMonthDTO> months) {
        final DividendTotalDTO total = new DividendTotalDTO();
        total.setReceived(sum(months.stream().map(DividendMonthDTO::getReceived).toList()));
        total.setForecast(sum(months.stream().map(DividendMonthDTO::getForecast).toList()));
        total.setSum(sum(Arrays.asList(total.getReceived(), total.getForecast())));
        return total;
    }

    /**
     * @return the sum of the amounts; {@code null} if all are {@code null}
     */
    private static DividendAmountDTO sum(final List<DividendAmountDTO> amounts) {
        DividendAmountDTO sum = null;
        for (final DividendAmountDTO amount : amounts) {
            if (amount != null) {
                sum = sum == null
                      ? new DividendAmountDTO(amount.getNet(), amount.getGross())
                      : sum.plus(amount);
            }
        }
        return sum;
    }
}
