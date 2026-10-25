package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.function.Function;

import lombok.Builder;
import lombok.Singular;

import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendAmountDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendMonthDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendMonthStatus;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendPaymentDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendPaymentType;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendReportDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.DividendTotalDTO;
import com.cycrilabs.vuestra.accounting.api.reports.entity.YearRangeDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;

/**
 * Calculates the dividend report of a year from the booked dividends; detached from the
 * database.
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
     * @param year the year of the report
     * @param today the current day
     * @param currency the currency of the report
     * @param firstDataDate the day of the first holding or dividend of any investment account;
     *         {@code null} without any
     * @param received the final dividend trades of the year
     */
    @Builder
    record Input(int year, LocalDate today, String currency, LocalDate firstDataDate,
                 @Singular("received") List<ReceivedDividend> received,
                 CurrencyConverter converter) {
    }

    private DividendReportCalculator() {
    }

    /**
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if an amount cannot be converted to the currency of the report
     */
    static DividendReportDTO calculate(final Input input) {
        final DividendReportDTO report = new DividendReportDTO();
        report.setYear(input.year());
        report.setCurrency(input.currency());
        if (input.firstDataDate() != null) {
            report.setAvailableYears(new YearRangeDTO(input.firstDataDate().getYear(),
                    input.today().getYear()));
        }

        final List<DividendPaymentDTO> received = input.received()
                .stream()
                .filter(dividend -> dividend.date().getYear() == input.year())
                .map(dividend -> toPayment(dividend, input))
                .sorted(BY_DATE)
                .toList();
        final Map<YearMonth, DividendAmountDTO> receivedByMonth =
                sumByMonth(received, payment -> YearMonth.parse(payment.getMonth()));

        for (int month = 1; month <= 12; month++) {
            final YearMonth yearMonth = YearMonth.of(input.year(), month);
            final DividendMonthDTO dto = new DividendMonthDTO();
            dto.setMonth(yearMonth.toString());
            if (isAvailable(yearMonth, input, report.getAvailableYears())) {
                dto.setStatus(DividendMonthStatus.RECEIVED);
                dto.setReceived(receivedByMonth.getOrDefault(yearMonth, DividendAmountDTO.zero()));
            } else {
                dto.setStatus(DividendMonthStatus.UNAVAILABLE);
            }
            report.getMonths().add(dto);
        }
        report.setTotal(total(report.getMonths()));
        report.getPayments().addAll(received);
        return report;
    }

    private static boolean isAvailable(final YearMonth month, final Input input,
            final YearRangeDTO availableYears) {
        return availableYears != null
                && month.getYear() >= availableYears.getFrom()
                && month.getYear() <= availableYears.getTo()
                && !month.isBefore(YearMonth.from(input.firstDataDate()));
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

    static void setSecurity(final DividendPaymentDTO payment, final ReportSecurity security) {
        payment.setSecurityId(security.id());
        payment.setTicker(security.ticker());
        payment.setName(security.name());
        payment.setSecurityCurrency(security.currency());
    }

    static Map<YearMonth, DividendAmountDTO> sumByMonth(final List<DividendPaymentDTO> payments,
            final Function<DividendPaymentDTO, YearMonth> month) {
        final Map<YearMonth, DividendAmountDTO> sums = new TreeMap<>();
        payments.forEach(payment -> sums.merge(month.apply(payment),
                new DividendAmountDTO(payment.getNet(), payment.getGross()),
                DividendAmountDTO::plus));
        return sums;
    }

    /**
     * Sums the months; months without an amount are ignored.
     */
    static DividendTotalDTO total(final List<DividendMonthDTO> months) {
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
