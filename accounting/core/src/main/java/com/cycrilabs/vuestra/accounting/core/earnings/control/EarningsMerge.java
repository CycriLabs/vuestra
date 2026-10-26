package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent;

/**
 * Applies an earnings event read from a provider to the stored event of the same security and
 * fiscal quarter.
 * <p>
 * Providers identify a quarter by its last day, by fiscal year and quarter or by both, and some
 * tell neither for upcoming announcements. A read event is therefore the stored one of the same
 * quarter if they have the same last day or the same fiscal year and quarter. Otherwise, a stored
 * event without a conflicting quarter is the same if it was announced on the same day or, as long
 * as one of them is not reported yet, within {@value #MATCH_DAYS} days: announced dates are moved
 * and quarterly announcements are about three months apart.
 * <p>
 * Corrected values are taken over, while a value the provider no longer tells is kept. A
 * {@code REPORTED} event replaces an {@code UPCOMING} one, but is never turned back into an
 * upcoming one, and its announcement date is not moved by an upcoming version.
 */
public final class EarningsMerge {
    /**
     * Maximum number of days between the announcement dates of a stored and a read event of
     * unknown quarter that are taken as the same announcement, if one is not reported yet.
     */
    static final int MATCH_DAYS = 40;

    /**
     * Outcome of applying a read event.
     */
    public enum Result {
        CREATED,
        UPDATED,
        UNCHANGED
    }

    private EarningsMerge() {
    }

    /**
     * The stored event of the same fiscal quarter as the read one; empty if there is none.
     *
     * @param stored the stored events of the security
     */
    public static Optional<EarningsEvent> find(final List<EarningsEvent> stored,
            final EarningsEventDTO event) {
        final Optional<EarningsEvent> sameQuarter = stored.stream()
                .filter(candidate -> isSameQuarter(candidate, event))
                .findFirst();
        if (sameQuarter.isPresent()) {
            return sameQuarter;
        }
        return stored.stream()
                .filter(candidate -> !isOtherQuarter(candidate, event))
                .filter(candidate -> candidate.getAnnouncementDate()
                        .equals(event.getAnnouncementDate())
                        || ((!candidate.isReported() || event.getReportedEps() == null)
                        && distance(candidate, event) <= MATCH_DAYS))
                .min(Comparator.comparingLong(candidate -> distance(candidate, event)));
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
    public static Result apply(final EarningsEventDTO event, final EarningsEvent stored,
            final String provider, final Instant retrievedAt) {
        final boolean keepAnnouncement = stored.getStatus() == EarningsEventStatus.REPORTED
                && event.getStatus() != EarningsEventStatus.REPORTED;
        boolean changed = false;
        changed |= update(event.getFiscalPeriodEnd(), stored::getFiscalPeriodEnd,
                stored::setFiscalPeriodEnd);
        changed |= update(event.getFiscalYear(), stored::getFiscalYear, stored::setFiscalYear);
        changed |= update(event.getFiscalQuarter(), stored::getFiscalQuarter,
                stored::setFiscalQuarter);
        if (!keepAnnouncement) {
            changed |= update(event.getAnnouncementDate(), stored::getAnnouncementDate,
                    stored::setAnnouncementDate);
        }
        if (stored.getAnnouncementTiming() == null || (!keepAnnouncement
                && event.getAnnouncementTiming() != EarningsAnnouncementTiming.UNKNOWN)) {
            changed |= update(event.getAnnouncementTiming(), stored::getAnnouncementTiming,
                    stored::setAnnouncementTiming);
        }
        changed |= updateAmount(event.getEstimatedEps(), stored::getEstimatedEps,
                stored::setEstimatedEps);
        changed |= updateAmount(event.getReportedEps(), stored::getReportedEps,
                stored::setReportedEps);
        changed |= updateAmount(event.getSurprise(), stored::getSurprise, stored::setSurprise);
        changed |= updateAmount(event.getSurprisePercent(), stored::getSurprisePercent,
                stored::setSurprisePercent);
        changed |= updateAmount(event.getEstimatedRevenue(), stored::getEstimatedRevenue,
                stored::setEstimatedRevenue);
        changed |= updateAmount(event.getReportedRevenue(), stored::getReportedRevenue,
                stored::setReportedRevenue);
        changed |= update(event.getCurrency(), stored::getCurrency, stored::setCurrency);
        if (stored.getStatus() != EarningsEventStatus.REPORTED) {
            changed |= update(event.getStatus(), stored::getStatus, stored::setStatus);
        }
        stored.setProvider(provider);
        stored.setRetrievedAt(retrievedAt);
        return changed ? Result.UPDATED : Result.UNCHANGED;
    }

    private static boolean isSameQuarter(final EarningsEvent stored,
            final EarningsEventDTO event) {
        final boolean samePeriodEnd = stored.getFiscalPeriodEnd() != null
                && stored.getFiscalPeriodEnd().equals(event.getFiscalPeriodEnd());
        final boolean sameFiscalQuarter = stored.getFiscalYear() != null
                && stored.getFiscalQuarter() != null
                && stored.getFiscalYear().equals(event.getFiscalYear())
                && stored.getFiscalQuarter().equals(event.getFiscalQuarter());
        return samePeriodEnd || sameFiscalQuarter;
    }

    /**
     * Whether the events are known to belong to different quarters.
     */
    private static boolean isOtherQuarter(final EarningsEvent stored,
            final EarningsEventDTO event) {
        final boolean otherPeriodEnd = stored.getFiscalPeriodEnd() != null
                && event.getFiscalPeriodEnd() != null
                && !stored.getFiscalPeriodEnd().equals(event.getFiscalPeriodEnd());
        final boolean otherFiscalQuarter = stored.getFiscalYear() != null
                && stored.getFiscalQuarter() != null
                && event.getFiscalYear() != null && event.getFiscalQuarter() != null
                && (!stored.getFiscalYear().equals(event.getFiscalYear())
                || !stored.getFiscalQuarter().equals(event.getFiscalQuarter()));
        return otherPeriodEnd || otherFiscalQuarter;
    }

    private static long distance(final EarningsEvent stored, final EarningsEventDTO event) {
        return Math.abs(ChronoUnit.DAYS.between(stored.getAnnouncementDate(),
                event.getAnnouncementDate()));
    }

    /**
     * Takes over a value the provider tells if it differs from the stored one.
     *
     * @return whether the stored value changed
     */
    private static <T> boolean update(final T value, final Supplier<T> stored,
            final Consumer<T> setter) {
        if (value == null || Objects.equals(value, stored.get())) {
            return false;
        }
        setter.accept(value);
        return true;
    }

    /**
     * Takes over an amount the provider tells if it differs from the stored one, ignoring the
     * scale.
     *
     * @return whether the stored amount changed
     */
    private static boolean updateAmount(final BigDecimal value, final Supplier<BigDecimal> stored,
            final Consumer<BigDecimal> setter) {
        if (value == null || stored.get() != null && value.compareTo(stored.get()) == 0) {
            return false;
        }
        setter.accept(value);
        return true;
    }
}
