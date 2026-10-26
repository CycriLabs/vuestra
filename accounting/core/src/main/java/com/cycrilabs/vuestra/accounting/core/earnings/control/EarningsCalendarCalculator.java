package com.cycrilabs.vuestra.accounting.core.earnings.control;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import lombok.Builder;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsScope;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsSecurityDTO;
import com.cycrilabs.vuestra.accounting.core.earnings.entity.EarningsEvent;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;

/**
 * Builds the earnings calendar from the stored data, detached from the database.
 */
public final class EarningsCalendarCalculator {
    private EarningsCalendarCalculator() {
    }

    /**
     * Data the calendar is built from.
     *
     * @param securities the securities of the scope
     * @param events the stored events of the securities announced in the period
     * @param securityIdsWithEvents the securities with any stored event, in or outside of the
     *         period
     */
    @Builder
    public record Input(LocalDate from, LocalDate to, EarningsScope scope, LocalDate today,
                        Set<UUID> watched, Set<UUID> owned,
                        Collection<Security> securities, List<EarningsEvent> events,
                        Set<UUID> securityIdsWithEvents, LocalDateTime lastSuccessAt) {
    }

    /**
     * The securities of a scope among the watched and the owned ones.
     */
    public static Set<UUID> select(final EarningsScope scope,
            final Set<UUID> watched, final Set<UUID> owned) {
        return switch (scope) {
            case WATCHED -> Set.copyOf(watched);
            case OWNED -> Set.copyOf(owned);
            case ALL -> {
                final Set<UUID> all = new HashSet<>(watched);
                all.addAll(owned);
                yield Set.copyOf(all);
            }
        };
    }

    /**
     * The calendar: the events of the securities of the scope ordered by announcement date and
     * ticker, each flagged as watched and owned, and the securities of the scope without any
     * stored event.
     */
    public static EarningsCalendarDTO calculate(final Input input) {
        final Set<UUID> selected = select(input.scope(), input.watched(),
                input.owned());
        final EarningsCalendarDTO calendar = new EarningsCalendarDTO();
        calendar.setFrom(input.from());
        calendar.setTo(input.to());
        calendar.setScope(input.scope());
        calendar.setLastSuccessAt(input.lastSuccessAt());
        input.events()
                .stream()
                .filter(event -> selected.contains(event.getSecurity().getId()))
                .filter(event -> !event.getAnnouncementDate().isBefore(input.from())
                        && !event.getAnnouncementDate().isAfter(input.to()))
                .map(event -> toEvent(event, input))
                .sorted(Comparator.comparing(EarningsCalendarEventDTO::getAnnouncementDate)
                        .thenComparing(EarningsCalendarEventDTO::getTicker,
                                Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .forEach(calendar.getEvents()::add);
        input.securities()
                .stream()
                .filter(security -> selected.contains(security.getId()))
                .filter(security -> !input.securityIdsWithEvents().contains(security.getId()))
                .map(security -> fill(new EarningsSecurityDTO(), security, input))
                .sorted(Comparator.comparing(EarningsSecurityDTO::getTicker,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .forEach(calendar.getSecuritiesWithoutData()::add);
        return calendar;
    }

    /**
     * The status shown: reported if the reported EPS is known, the provider reported it or the
     * announcement date has passed, upcoming otherwise.
     */
    static EarningsEventStatus status(final EarningsEvent event, final LocalDate today) {
        return event.isReported() || event.getStatus() == EarningsEventStatus.REPORTED
                || event.getAnnouncementDate().isBefore(today)
               ? EarningsEventStatus.REPORTED
               : EarningsEventStatus.UPCOMING;
    }

    private static EarningsCalendarEventDTO toEvent(final EarningsEvent event,
            final Input input) {
        final EarningsCalendarEventDTO dto = fill(new EarningsCalendarEventDTO(),
                event.getSecurity(), input);
        dto.setId(event.getId());
        dto.setFiscalPeriod(EarningsEventDTO.fiscalPeriod(event.getFiscalYear(),
                event.getFiscalQuarter()));
        dto.setFiscalYear(event.getFiscalYear());
        dto.setFiscalQuarter(event.getFiscalQuarter());
        dto.setFiscalPeriodEnd(event.getFiscalPeriodEnd());
        dto.setAnnouncementDate(event.getAnnouncementDate());
        dto.setAnnouncementTiming(event.getAnnouncementTiming());
        dto.setStatus(status(event, input.today()));
        dto.setEstimatedEps(event.getEstimatedEps());
        dto.setReportedEps(event.getReportedEps());
        dto.setSurprise(event.getSurprise());
        dto.setSurprisePercent(event.getSurprisePercent());
        dto.setEstimatedRevenue(event.getEstimatedRevenue());
        dto.setReportedRevenue(event.getReportedRevenue());
        dto.setCurrency(event.getCurrency());
        return dto;
    }

    private static <T extends EarningsSecurityDTO> T fill(final T dto, final Security security,
            final Input input) {
        dto.setSecurityId(security.getId());
        dto.setTicker(security.getTicker());
        dto.setName(security.getName());
        dto.setIsin(security.getIsin());
        dto.setExchangeOperatingMic(security.getExchangeOperatingMic());
        dto.setWatched(input.watched().contains(security.getId()));
        dto.setOwned(input.owned().contains(security.getId()));
        return dto;
    }
}
