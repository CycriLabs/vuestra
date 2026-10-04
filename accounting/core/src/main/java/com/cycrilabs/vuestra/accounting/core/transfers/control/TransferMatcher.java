package com.cycrilabs.vuestra.accounting.core.transfers.control;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.shared.entity.MoneyDirection;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;

/**
 * Finds pairs of transactions that look like the two sides of a transfer. For every outflow, the
 * inflow on another account with the exact opposite amount in the same currency and the closest
 * date (within the maximum date difference) is chosen; every transaction is used at most once
 * and rejected pairs are skipped.
 * <p>
 * Transactions in different currencies are not matched, because that requires exchange rates.
 */
public final class TransferMatcher {
    private TransferMatcher() {
    }

    /**
     * A suggested transfer.
     */
    public record Match(Transaction outflow, Transaction inflow) {
    }

    /**
     * A pair of transactions rejected as transfer.
     */
    public record Pair(UUID outflowTransactionId, UUID inflowTransactionId) {
    }

    /**
     * @param candidates final transactions that are not part of a transfer
     * @param rejected pairs that must not be suggested
     * @param maxDateDifferenceDays the maximum number of days between the two transactions
     * @return the suggested transfers
     */
    public static List<Match> match(final List<Transaction> candidates, final Set<Pair> rejected,
            final int maxDateDifferenceDays) {
        final Comparator<Transaction> byDateAndId = Comparator
                .comparing(Transaction::getDate)
                .thenComparing(Transaction::getId);
        final List<Transaction> outflows = candidates.stream()
                .filter(transaction -> MoneyDirection.isOutflow(transaction.getAmount()))
                .sorted(byDateAndId)
                .toList();
        final List<Transaction> inflows = candidates.stream()
                .filter(transaction -> MoneyDirection.isInflow(transaction.getAmount()))
                .sorted(byDateAndId)
                .toList();

        final Set<UUID> used = new HashSet<>();
        final List<Match> matches = new ArrayList<>();
        for (final Transaction outflow : outflows) {
            final Optional<Transaction> inflow = inflows.stream()
                    .filter(candidate -> !used.contains(candidate.getId()))
                    .filter(candidate -> isMatch(outflow, candidate, rejected,
                            maxDateDifferenceDays))
                    .min(Comparator.comparingLong(candidate -> daysBetween(outflow, candidate)));
            inflow.ifPresent(match -> {
                used.add(match.getId());
                matches.add(new Match(outflow, match));
            });
        }
        return matches;
    }

    private static boolean isMatch(final Transaction outflow, final Transaction inflow,
            final Set<Pair> rejected, final int maxDateDifferenceDays) {
        return !outflow.getAccountId().equals(inflow.getAccountId())
                && outflow.getCurrency().equals(inflow.getCurrency())
                && outflow.getAmount().add(inflow.getAmount()).signum() == 0
                && daysBetween(outflow, inflow) <= maxDateDifferenceDays
                && !rejected.contains(new Pair(outflow.getId(), inflow.getId()));
    }

    private static long daysBetween(final Transaction outflow, final Transaction inflow) {
        return Math.abs(ChronoUnit.DAYS.between(outflow.getDate(), inflow.getDate()));
    }
}
