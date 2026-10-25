package com.cycrilabs.vuestra.accounting.core.reporting.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendAmountDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendMonthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendMonthStatus;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendPaymentDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendPaymentType;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendSecurityDTO;
import com.cycrilabs.vuestra.accounting.core.reporting.control.DividendReportCalculator.Position;
import com.cycrilabs.vuestra.accounting.core.reporting.control.DividendReportCalculator.ReceivedDividend;
import com.cycrilabs.vuestra.accounting.core.reporting.control.DividendReportCalculator.ReportSecurity;
import com.cycrilabs.vuestra.accounting.core.reporting.control.DividendReportCalculator.StoredDividend;

class DividendReportCalculatorTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 10, 25);
    private static final ReportSecurity ALLIANZ =
            new ReportSecurity(UUID.randomUUID(), "ALV", "Allianz SE", "EUR");
    private static final ReportSecurity IBM =
            new ReportSecurity(UUID.randomUUID(), "IBM", "IBM", "USD");
    private static final CurrencyConverter CONVERTER = CurrencyConverter.of(List.of(
            new CurrencyConverter.Rate("EUR", "USD", LocalDate.of(2020, 1, 1),
                    new BigDecimal("1.25"))));

    private static ReceivedDividend received(final ReportSecurity security, final String date,
            final String net, final String gross, final String currency) {
        return new ReceivedDividend(security, LocalDate.parse(date), new BigDecimal("10"),
                new BigDecimal("1.5"), new BigDecimal(net), new BigDecimal(gross), currency);
    }

    private static DividendReportCalculator.Input.InputBuilder input(final int year) {
        return DividendReportCalculator.Input.builder()
                .year(year)
                .today(TODAY)
                .currency("EUR")
                .firstDataDate(LocalDate.of(2024, 3, 15))
                .forecastYears(1)
                .matchDays(10)
                .converter(CONVERTER);
    }

    /**
     * Position with the quantities from the given days on, e.g. {@code "2024-03-15", "10"}.
     */
    private static Position position(final ReportSecurity security, final String... changes) {
        final TreeMap<LocalDate, BigDecimal> quantities = new TreeMap<>();
        for (int i = 0; i < changes.length; i += 2) {
            quantities.put(LocalDate.parse(changes[i]), new BigDecimal(changes[i + 1]));
        }
        return new Position(security, quantities);
    }

    private static StoredDividend stored(final ReportSecurity security, final String exDate,
            final String paymentDate, final String amount) {
        return new StoredDividend(security.id(), LocalDate.parse(exDate),
                paymentDate == null ? null : LocalDate.parse(paymentDate),
                new BigDecimal(amount), security.currency());
    }

    private static List<DividendPaymentDTO> expected(final DividendReportDTO report) {
        return report.getPayments()
                .stream()
                .filter(payment -> payment.getType() != DividendPaymentType.RECEIVED)
                .toList();
    }

    static void assertAmount(final DividendAmountDTO amount, final String net,
            final String gross) {
        assertThat(amount).isNotNull();
        assertThat(amount.getNet()).isEqualByComparingTo(net);
        assertThat(amount.getGross()).isEqualByComparingTo(gross);
    }

    private static DividendMonthDTO month(final DividendReportDTO report, final int month) {
        return report.getMonths().get(month - 1);
    }

    @Test
    void sumsTheReceivedDividendsPerMonthInTheReportCurrency() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .received(received(ALLIANZ, "2026-05-11", "113.53", "154.00", "EUR"))
                .received(received(IBM, "2026-03-10", "12.50", "16.25", "USD"))
                .received(received(IBM, "2026-06-10", "12.50", "16.25", "USD"))
                .received(received(ALLIANZ, "2026-05-20", "1.47", "2.00", "EUR"))
                .build());

        assertThat(report.getYear()).isEqualTo(2026);
        assertThat(report.getCurrency()).isEqualTo("EUR");
        assertThat(report.getMonths()).hasSize(12)
                .extracting(DividendMonthDTO::getMonth)
                .startsWith("2026-01", "2026-02").endsWith("2026-12");
        assertAmount(month(report, 5).getReceived(), "115.00", "156.00");
        // 12.50 USD / 1.25
        assertAmount(month(report, 3).getReceived(), "10.00", "13.00");
        assertThat(month(report, 4).getReceived())
                .extracting(DividendAmountDTO::getNet, DividendAmountDTO::getGross)
                .containsExactly(BigDecimal.ZERO, BigDecimal.ZERO);
        assertThat(report.getMonths()).extracting(DividendMonthDTO::getForecast)
                .containsOnlyNulls();
    }

    @Test
    void totalsEqualTheSumOfTheMonths() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .received(received(ALLIANZ, "2026-05-11", "113.53", "154.00", "EUR"))
                .received(received(IBM, "2026-03-10", "12.50", "16.25", "USD"))
                .build());

        assertAmount(report.getTotal().getReceived(), "123.53", "167.00");
        assertThat(report.getTotal().getForecast()).isNull();
        assertAmount(report.getTotal().getSum(), "123.53", "167.00");
    }

    @Test
    void listsTheReceivedPaymentsByDate() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .received(received(ALLIANZ, "2026-05-11", "113.53", "154.00", "EUR"))
                .received(received(IBM, "2026-03-10", "12.50", "16.25", "USD"))
                .build());

        assertThat(report.getPayments())
                .extracting(DividendPaymentDTO::getMonth, DividendPaymentDTO::getType,
                        DividendPaymentDTO::getTicker, DividendPaymentDTO::getName,
                        DividendPaymentDTO::getPaymentDate, DividendPaymentDTO::getExDate,
                        DividendPaymentDTO::getSecurityCurrency,
                        payment -> payment.getNet().stripTrailingZeros().toPlainString())
                .containsExactly(
                        tuple("2026-03", DividendPaymentType.RECEIVED, "IBM", "IBM",
                                LocalDate.of(2026, 3, 10), null, "USD", "10"),
                        tuple("2026-05", DividendPaymentType.RECEIVED, "ALV", "Allianz SE",
                                LocalDate.of(2026, 5, 11), null, "EUR",
                                "113.53"));
        assertThat(report.getPayments().getFirst())
                .extracting(DividendPaymentDTO::getQuantity, DividendPaymentDTO::getAmountPerShare)
                .containsExactly(new BigDecimal("10"), new BigDecimal("1.5"));
    }

    @Test
    void marksTheMonthsBeforeTheFirstHoldingAsUnavailable() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2024).build());

        assertThat(report.getMonths()).extracting(DividendMonthDTO::getStatus)
                .startsWith(DividendMonthStatus.UNAVAILABLE, DividendMonthStatus.UNAVAILABLE,
                        DividendMonthStatus.RECEIVED);
        assertThat(month(report, 1).getReceived()).isNull();
        assertThat(month(report, 3).getReceived().getNet()).isZero();
        assertThat(report.getTotal().getReceived().getNet()).isZero();
    }

    @Test
    void reportsTheYearsWithData() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026).build());

        assertThat(report.getAvailableYears().getFrom()).isEqualTo(2024);
        assertThat(report.getAvailableYears().getTo()).isEqualTo(2026);
    }

    @Test
    void marksAllMonthsOfAYearOutsideTheRangeAsUnavailable() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2020).build());

        assertThat(report.getMonths()).extracting(DividendMonthDTO::getStatus)
                .containsOnly(DividendMonthStatus.UNAVAILABLE);
        assertThat(report.getTotal().getReceived()).isNull();
        assertThat(report.getTotal().getSum()).isNull();
    }

    @Test
    void hasNoYearsWithoutAnyTrade() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .firstDataDate(null)
                .build());

        assertThat(report.getAvailableYears()).isNull();
        assertThat(report.getMonths()).extracting(DividendMonthDTO::getStatus)
                .containsOnly(DividendMonthStatus.UNAVAILABLE);
    }

    @Test
    void failsWithoutExchangeRate() {
        final DividendReportCalculator.Input input = input(2026)
                .received(received(IBM, "2026-03-10", "12.50", "16.25", "CHF"))
                .build();

        assertThatThrownBy(() -> DividendReportCalculator.calculate(input))
                .isInstanceOf(MissingExchangeRateException.class);
    }

    @Test
    void forecastsAnnouncedDividendsForTodaysQuantityIfTheExDateIsAhead() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(IBM, "2024-03-15", "10", "2026-09-01", "20"))
                .dividend(stored(IBM, "2026-11-10", "2026-12-10", "1.69"))
                .build());

        assertThat(expected(report))
                .extracting(DividendPaymentDTO::getType, DividendPaymentDTO::getExDate,
                        DividendPaymentDTO::getPaymentDate, DividendPaymentDTO::getMonth,
                        payment -> payment.getQuantity().toPlainString(),
                        DividendPaymentDTO::getSecurityCurrency)
                .containsExactly(tuple(DividendPaymentType.ANNOUNCED, LocalDate.of(2026, 11, 10),
                        LocalDate.of(2026, 12, 10), "2026-12", "20", "USD"));
        // 20 * 1.69 USD = 33.80 USD at the latest rate of 1.25
        assertAmount(month(report, 12).getForecast(), "27.04", "27.04");
        assertThat(expected(report).getFirst().isNetEstimated()).isTrue();
    }

    @Test
    void forecastsAnnouncedDividendsForTheQuantityBeforeAPassedExDate() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(ALLIANZ, "2024-03-15", "10", "2026-10-20", "30"))
                .dividend(stored(ALLIANZ, "2026-10-20", "2026-11-05", "2.00"))
                .build());

        assertThat(expected(report)).extracting(payment -> payment.getQuantity().toPlainString())
                .containsExactly("10");
        assertAmount(month(report, 11).getForecast(), "20", "20");
    }

    @Test
    void estimatesDividendsFromTheLastTwelveMonthsUntilTheHorizon() {
        final DividendReportCalculator.Input.InputBuilder input = input(2027)
                .position(position(ALLIANZ, "2024-03-15", "10"))
                .dividend(stored(ALLIANZ, "2025-05-08", "2025-05-12", "13.80"))
                .dividend(stored(ALLIANZ, "2026-05-07", "2026-05-11", "15.40"));

        final DividendReportDTO report = DividendReportCalculator.calculate(input.build());

        assertThat(expected(report))
                .extracting(DividendPaymentDTO::getType, DividendPaymentDTO::getExDate,
                        DividendPaymentDTO::getPaymentDate,
                        payment -> payment.getAmountPerShare().toPlainString())
                .containsExactly(tuple(DividendPaymentType.ESTIMATED, LocalDate.of(2027, 5, 7),
                        LocalDate.of(2027, 5, 11), "15.40"));
        assertAmount(month(report, 5).getForecast(), "154.00", "154.00");
        assertThat(report.getMonths()).extracting(DividendMonthDTO::getStatus)
                .containsOnly(DividendMonthStatus.FORECAST);
        assertThat(report.getAvailableYears().getTo()).isEqualTo(2027);
        assertThat(DividendReportCalculator.calculate(input.year(2028).build()).getMonths())
                .extracting(DividendMonthDTO::getStatus)
                .containsOnly(DividendMonthStatus.UNAVAILABLE);
    }

    @Test
    void doesNotEstimateMonthsWithAnAnnouncedDividend() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(IBM, "2024-03-15", "10"))
                .dividend(stored(IBM, "2025-11-10", "2025-12-10", "1.68"))
                .dividend(stored(IBM, "2026-11-10", "2026-12-09", "1.69"))
                .build());

        assertThat(expected(report))
                .extracting(DividendPaymentDTO::getType, DividendPaymentDTO::getPaymentDate)
                .containsExactly(tuple(DividendPaymentType.ANNOUNCED,
                        LocalDate.of(2026, 12, 9)));
    }

    @Test
    void leavesOutExpectedPaymentsThatAreAlreadyBooked() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .today(LocalDate.of(2026, 12, 5))
                .position(position(IBM, "2024-03-15", "10"))
                .dividend(stored(IBM, "2026-11-10", "2026-12-10", "1.69"))
                .received(received(IBM, "2026-12-03", "12.50", "16.90", "USD"))
                .build());

        assertThat(expected(report)).isEmpty();
        assertThat(month(report, 12).getStatus()).isEqualTo(DividendMonthStatus.PARTIAL);
        assertAmount(month(report, 12).getReceived(), "10.00", "13.52");
        assertAmount(month(report, 12).getForecast(), "0", "0");
    }

    @Test
    void appliesTheNetRatioOfTheDividendsBookedInTheLastTwelveMonths() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(ALLIANZ, "2024-03-15", "10"))
                .dividend(stored(ALLIANZ, "2026-11-20", "2026-11-24", "10.00"))
                .received(received(ALLIANZ, "2026-05-11", "113.53", "154.00", "EUR"))
                .received(received(ALLIANZ, "2025-05-12", "50.00", "50.00", "EUR"))
                .build());

        final DividendPaymentDTO payment = expected(report).getFirst();
        assertThat(payment.getGross()).isEqualByComparingTo("100.00");
        // 113.53 / 154.00
        assertThat(payment.getNet()).isEqualByComparingTo("73.7208");
        assertThat(payment.isNetEstimated()).isFalse();
    }

    @Test
    void ignoresSecuritiesThatAreNoLongerHeld() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(IBM, "2024-03-15", "10", "2026-06-01", "0"))
                .position(position(ALLIANZ, "2024-03-15", "10"))
                .dividend(stored(ALLIANZ, "2026-05-07", "2026-05-11", "15.40"))
                .build());

        assertThat(expected(report)).isEmpty();
        assertThat(report.getSecuritiesWithoutData()).isEmpty();
    }

    @Test
    void marksTheCurrentMonthPartialAndFutureMonthsForecast() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(ALLIANZ, "2024-03-15", "10"))
                .dividend(stored(ALLIANZ, "2026-05-07", "2026-05-11", "15.40"))
                .received(received(ALLIANZ, "2026-10-02", "30.00", "35.29", "EUR"))
                .build());

        assertThat(report.getMonths()).extracting(DividendMonthDTO::getStatus)
                .containsSequence(DividendMonthStatus.RECEIVED, DividendMonthStatus.PARTIAL,
                        DividendMonthStatus.FORECAST, DividendMonthStatus.FORECAST);
        assertAmount(month(report, 10).getReceived(), "30.00", "35.29");
        assertAmount(month(report, 10).getForecast(), "0", "0");
        assertThat(month(report, 11).getReceived()).isNull();
        assertAmount(month(report, 11).getForecast(), "0", "0");
        assertAmount(report.getTotal().getSum(), "30.00", "35.29");
        assertThat(report.getAvailableYears().getTo()).isEqualTo(2027);
    }

    @Test
    void marksTheForecastUnavailableWithoutDividendData() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(IBM, "2024-03-15", "10"))
                .received(received(IBM, "2026-10-02", "12.50", "16.90", "USD"))
                .build());

        assertThat(report.getMonths()).extracting(DividendMonthDTO::getStatus)
                .containsSequence(DividendMonthStatus.RECEIVED, DividendMonthStatus.RECEIVED,
                        DividendMonthStatus.UNAVAILABLE, DividendMonthStatus.UNAVAILABLE);
        assertThat(month(report, 10).getForecast()).isNull();
        assertThat(report.getAvailableYears().getTo()).isEqualTo(2026);
        assertThat(report.getSecuritiesWithoutData())
                .extracting(DividendSecurityDTO::getTicker)
                .containsExactly("IBM");
    }

    @Test
    void sumsReceivedAndForecastInTheTotal() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2026)
                .position(position(IBM, "2024-03-15", "10"))
                .dividend(stored(IBM, "2026-11-10", "2026-12-10", "1.25"))
                .received(received(IBM, "2026-09-10", "12.50", "12.50", "USD"))
                .build());

        assertAmount(report.getTotal().getReceived(), "10.00", "10.00");
        assertAmount(report.getTotal().getForecast(), "10.00", "10.00");
        assertAmount(report.getTotal().getSum(), "20.00", "20.00");
        assertThat(report.getPayments()).extracting(DividendPaymentDTO::getType)
                .containsExactly(DividendPaymentType.RECEIVED, DividendPaymentType.ANNOUNCED);
    }

    @Test
    void reportsTheLastSynchronization() {
        final LocalDateTime lastSyncAt = LocalDateTime.of(2026, 10, 25, 6, 0);

        assertThat(DividendReportCalculator.calculate(input(2026).lastSyncAt(lastSyncAt).build())
                .getLastSyncAt()).isEqualTo(lastSyncAt);
    }

    @Test
    void repeatsAnnouncedDividendsAndTheLatestDividendOfAMonth() {
        final DividendReportDTO report = DividendReportCalculator.calculate(input(2027)
                .position(position(IBM, "2024-03-15", "10"))
                .dividend(stored(IBM, "2025-11-10", "2025-12-10", "1.68"))
                .dividend(stored(IBM, "2026-11-10", "2026-12-10", "1.69"))
                .build());

        assertThat(expected(report))
                .extracting(DividendPaymentDTO::getType, DividendPaymentDTO::getPaymentDate,
                        payment -> payment.getAmountPerShare().toPlainString())
                .containsExactly(tuple(DividendPaymentType.ESTIMATED,
                        LocalDate.of(2027, 12, 10), "1.69"));
    }
}
