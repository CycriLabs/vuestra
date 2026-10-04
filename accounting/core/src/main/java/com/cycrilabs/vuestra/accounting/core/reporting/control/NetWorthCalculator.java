package com.cycrilabs.vuestra.accounting.core.reporting.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.NavigableMap;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountClassification;
import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator;
import com.cycrilabs.vuestra.accounting.core.exchangerates.control.CurrencyConverter;

/**
 * Calculates the net worth (assets minus liabilities) from the daily balances of the accounts.
 * Market movements and valuations change the net worth without being income.
 */
public final class NetWorthCalculator {
    private NetWorthCalculator() {
    }

    /**
     * Daily balances of an account.
     */
    public record AccountBalances(AccountClassification classification, String currency,
                                  NavigableMap<LocalDate, BigDecimal> balances) {
    }

    public record Point(LocalDate date, BigDecimal assets, BigDecimal liabilities) {
        public BigDecimal netWorth() {
            return assets.subtract(liabilities);
        }
    }

    /**
     * @param accounts the accounts with their balances; each map must contain the last balance
     *                 before the first date, if any
     * @param dates the dates of the data points
     * @param converter the converter for accounts in other currencies
     * @param currency the currency of the result
     */
    public static List<Point> calculate(final List<AccountBalances> accounts,
            final List<LocalDate> dates, final CurrencyConverter converter,
            final String currency) {
        return dates.stream()
                .map(date -> {
                    BigDecimal assets = BigDecimal.ZERO;
                    BigDecimal liabilities = BigDecimal.ZERO;
                    for (final AccountBalances account : accounts) {
                        final BigDecimal original =
                                BalanceCalculator.balanceAt(account.balances(), date);
                        if (original.signum() == 0) {
                            // no exchange rate needed for empty accounts
                            continue;
                        }
                        final BigDecimal balance = converter.convert(original,
                                account.currency(), currency, date);
                        if (account.classification() == AccountClassification.ASSET) {
                            assets = assets.add(balance);
                        } else {
                            liabilities = liabilities.add(balance);
                        }
                    }
                    return new Point(date, assets, liabilities);
                })
                .toList();
    }
}
