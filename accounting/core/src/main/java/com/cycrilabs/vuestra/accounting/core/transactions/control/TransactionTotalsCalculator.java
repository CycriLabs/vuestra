package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionTotalsDTO;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;

/**
 * Converts the daily sums of transactions into the totals of the requested currency. The sums of
 * a day are converted with the exchange rate of that day.
 */
public final class TransactionTotalsCalculator {
    private TransactionTotalsCalculator() {
    }

    /**
     * Sums of the transactions of one currency on one day.
     *
     * @param debit the sum of the negative amounts (negative or zero)
     * @param credit the sum of the positive amounts (positive or zero)
     */
    public record DailySum(String currency, LocalDate date, BigDecimal debit, BigDecimal credit) {
    }

    /**
     * @throws com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException
     *         if a sum cannot be converted into the currency
     */
    public static TransactionTotalsDTO calculate(final List<DailySum> sums,
            final CurrencyConverter converter, final String currency) {
        BigDecimal debit = BigDecimal.ZERO;
        BigDecimal credit = BigDecimal.ZERO;
        for (final DailySum sum : sums) {
            debit = debit.subtract(
                    converter.convert(sum.debit(), sum.currency(), currency, sum.date()));
            credit = credit.add(
                    converter.convert(sum.credit(), sum.currency(), currency, sum.date()));
        }
        return new TransactionTotalsDTO(currency, debit, credit);
    }
}
