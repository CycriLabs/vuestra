package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsScope;
import com.cycrilabs.vuestra.accounting.core.earnings.boundary.EarningsRepository;
import com.cycrilabs.vuestra.accounting.core.investments.boundary.InvestmentsRepository;
import com.cycrilabs.vuestra.accounting.core.watchlist.boundary.WatchlistRepository;

/**
 * Reads the data of the earnings calendar; the calendar only shows stored earnings and never
 * calls the provider. Called within a transaction.
 */
@ApplicationScoped
public class EarningsCalendarBuilder {
    /**
     * Number of months before and after today the calendar covers by default.
     */
    static final int DEFAULT_MONTHS = 3;

    private final EarningsRepository repository;
    private final WatchlistRepository watchlistRepository;
    private final InvestmentsRepository investmentsRepository;
    private final Clock clock;

    @Inject
    public EarningsCalendarBuilder(final EarningsRepository repository,
            final WatchlistRepository watchlistRepository,
            final InvestmentsRepository investmentsRepository) {
        this(repository, watchlistRepository, investmentsRepository, Clock.systemDefaultZone());
    }

    EarningsCalendarBuilder(final EarningsRepository repository,
            final WatchlistRepository watchlistRepository,
            final InvestmentsRepository investmentsRepository, final Clock clock) {
        this.repository = repository;
        this.watchlistRepository = watchlistRepository;
        this.investmentsRepository = investmentsRepository;
        this.clock = clock;
    }

    /**
     * @throws IllegalArgumentException if the period ends before it starts
     */
    public EarningsCalendarDTO build(final EarningsCalendarFilterDTO filter,
            final Collection<UUID> accountIds) {
        final LocalDate today = LocalDate.now(clock);
        final LocalDate from = filter.getFrom() == null
                               ? today.minusMonths(DEFAULT_MONTHS)
                               : filter.getFrom();
        final LocalDate to = filter.getTo() == null
                             ? today.plusMonths(DEFAULT_MONTHS)
                             : filter.getTo();
        if (to.isBefore(from)) {
            throw new IllegalArgumentException("The period from " + from + " to " + to
                    + " ends before it starts");
        }
        final EarningsScope scope = filter.getScope() == null
                                    ? EarningsScope.ALL
                                    : filter.getScope();
        final Set<UUID> watched = watchlistRepository.findAll()
                .stream()
                .map(entry -> entry.getSecurity().getId())
                .collect(Collectors.toSet());
        final Set<UUID> owned = new HashSet<>(
                investmentsRepository.findHeldSecurityIds(accountIds, today));
        final Set<UUID> selected = EarningsCalendarCalculator.select(scope, watched, owned);
        return EarningsCalendarCalculator.calculate(EarningsCalendarCalculator.Input.builder()
                .from(from)
                .to(to)
                .scope(scope)
                .today(today)
                .watched(watched)
                .owned(owned)
                .securities(repository.findSecurities(selected))
                .events(repository.findEventsAnnouncedIn(selected, from, to))
                .securityIdsWithEvents(repository.findSecurityIdsWithEvents(selected))
                .lastSuccessAt(repository.findLastSyncSuccess()
                        .map(instant -> LocalDateTime.ofInstant(instant, clock.getZone()))
                        .orElse(null))
                .build());
    }
}
