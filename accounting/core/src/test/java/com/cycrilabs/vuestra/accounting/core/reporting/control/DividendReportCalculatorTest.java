package com.cycrilabs.vuestra.accounting.core.reporting.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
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
import com.cycrilabs.vuestra.accounting.core.reporting.control.DividendReportCalculator.ReceivedDividend;
import com.cycrilabs.vuestra.accounting.core.reporting.control.DividendReportCalculator.ReportSecurity;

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
                .converter(CONVERTER);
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
}
