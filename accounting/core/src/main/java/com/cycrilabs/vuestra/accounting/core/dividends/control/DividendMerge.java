package com.cycrilabs.vuestra.accounting.core.dividends.control;

import java.time.Instant;
import java.util.Objects;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.dividends.entity.SecurityDividend;

/**
 * Applies a dividend event read from a provider to the stored event of the same security and ex
 * date: corrected amounts and dates are taken over, while a date or currency the provider no
 * longer tells is kept. A {@code PAID} event replaces an {@code ANNOUNCED} one, but is never
 * turned back into an announced one.
 */
public final class DividendMerge {
    /**
     * Outcome of applying a read event.
     */
    public enum Result {
        CREATED,
        UPDATED,
        UNCHANGED
    }

    private DividendMerge() {
    }

    /**
     * Applies the read event to the stored one and records when and from which provider it was
     * read.
     *
     * @param event a valid event; its currency is the one of the security if the provider did
     *         not tell it
     * @return {@link Result#UPDATED} if a field of the event changed and
     *         {@link Result#UNCHANGED} otherwise
     */
    public static Result apply(final DividendEventDTO event, final SecurityDividend stored,
            final String provider, final Instant retrievedAt) {
        boolean changed = false;
        if (event.getDeclarationDate() != null
                && !event.getDeclarationDate().equals(stored.getDeclarationDate())) {
            stored.setDeclarationDate(event.getDeclarationDate());
            changed = true;
        }
        if (event.getRecordDate() != null
                && !event.getRecordDate().equals(stored.getRecordDate())) {
            stored.setRecordDate(event.getRecordDate());
            changed = true;
        }
        if (event.getPaymentDate() != null
                && !event.getPaymentDate().equals(stored.getPaymentDate())) {
            stored.setPaymentDate(event.getPaymentDate());
            changed = true;
        }
        if (stored.getAmountPerShare() == null
                || event.getAmountPerShare().compareTo(stored.getAmountPerShare()) != 0) {
            stored.setAmountPerShare(event.getAmountPerShare());
            changed = true;
        }
        if (event.getCurrency() != null && !event.getCurrency().equals(stored.getCurrency())) {
            stored.setCurrency(event.getCurrency());
            changed = true;
        }
        if (stored.getStatus() != DividendStatus.PAID
                && !Objects.equals(event.getStatus(), stored.getStatus())) {
            stored.setStatus(event.getStatus());
            changed = true;
        }
        stored.setProvider(provider);
        stored.setRetrievedAt(retrievedAt);
        return changed ? Result.UPDATED : Result.UNCHANGED;
    }
}
