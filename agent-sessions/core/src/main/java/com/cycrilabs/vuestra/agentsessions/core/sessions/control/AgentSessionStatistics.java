package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.SessionGroupTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.SessionIntervalTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.SessionTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TokenTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TopSessionDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.SessionTokens;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.TokenUsage;

/**
 * Computes the totals of sessions.
 */
final class AgentSessionStatistics {
    private static final Comparator<SessionGroupTotalsDTO> MOST_TOKENS_FIRST = Comparator
            .comparingLong((SessionGroupTotalsDTO group) -> group.getTokens().getTotal())
            .thenComparingLong(SessionTotalsDTO::getSessions)
            .reversed()
            .thenComparing(SessionGroupTotalsDTO::getValue,
                    Comparator.nullsLast(Comparator.naturalOrder()));

    private AgentSessionStatistics() {
    }

    /**
     * @param sessions
     *         all sessions started in the period, in any order
     * @param top
     *         the sessions with the most tokens, in order
     */
    static AgentSessionStatisticsDTO of(final StatisticsPeriod period,
            final Collection<SessionTokens> sessions, final List<AgentSession> top) {
        final AgentSessionStatisticsDTO statistics = new AgentSessionStatisticsDTO();
        statistics.setInterval(period.interval());
        statistics.setTimeZone(period.timeZone().getId());
        statistics.setTotals(totals(sessions));
        statistics.setOverTime(overTime(period, sessions));
        statistics.setByRole(groups(sessions, SessionTokens::agentRole));
        statistics.setByRepository(byRepository(sessions));
        statistics.setByModel(groups(sessions, SessionTokens::model));
        statistics.setTopSessions(top.stream().map(AgentSessionStatistics::topSession).toList());
        return statistics;
    }

    private static SessionTotalsDTO totals(final Collection<SessionTokens> sessions) {
        final SessionTotalsDTO totals = new SessionTotalsDTO();
        sessions.forEach(session -> add(totals, session));
        return totals;
    }

    private static List<SessionIntervalTotalsDTO> overTime(final StatisticsPeriod period,
            final Collection<SessionTokens> sessions) {
        final Map<LocalDate, SessionIntervalTotalsDTO> intervals = new TreeMap<>();
        period.starts().forEach(start -> intervals.put(start, interval(start)));
        for (final SessionTokens session : sessions) {
            add(intervals.get(period.startOf(session.startTime())), session);
        }
        return List.copyOf(intervals.values());
    }

    private static SessionIntervalTotalsDTO interval(final LocalDate start) {
        final SessionIntervalTotalsDTO interval = new SessionIntervalTotalsDTO();
        interval.setStart(start);
        return interval;
    }

    private static List<SessionGroupTotalsDTO> byRepository(
            final Collection<SessionTokens> sessions) {
        final Map<String, String> spellings = new HashMap<>();
        sessions.stream()
                .filter(session -> session.repository() != null)
                .sorted(Comparator.comparing(SessionTokens::startTime)
                        .thenComparing(SessionTokens::repository))
                .forEach(session -> spellings.put(ignoreCase(session.repository()),
                        session.repository()));
        return groups(sessions, session -> session.repository() == null
                                           ? null
                                           : spellings.get(ignoreCase(session.repository())));
    }

    private static String ignoreCase(final String repository) {
        return repository.toLowerCase(Locale.ROOT);
    }

    private static List<SessionGroupTotalsDTO> groups(final Collection<SessionTokens> sessions,
            final Function<SessionTokens, String> value) {
        // a HashMap, as sessions without a value have the key null
        final Map<String, SessionGroupTotalsDTO> groups = new HashMap<>();
        for (final SessionTokens session : sessions) {
            add(groups.computeIfAbsent(value.apply(session), AgentSessionStatistics::group),
                    session);
        }
        return groups.values().stream().sorted(MOST_TOKENS_FIRST).toList();
    }

    private static SessionGroupTotalsDTO group(final String value) {
        final SessionGroupTotalsDTO group = new SessionGroupTotalsDTO();
        group.setValue(value);
        return group;
    }

    private static TopSessionDTO topSession(final AgentSession session) {
        final TopSessionDTO top = new TopSessionDTO();
        top.setId(session.getId());
        top.setTitle(session.getTitle());
        top.setAgentRole(session.getAgentRole());
        top.setRepository(session.getRepository());
        top.setModel(session.getModel());
        top.setStartTime(session.getStartTime());
        top.setTokens(new TokenTotalsDTO());
        add(top.getTokens(), session.getTokenUsage());
        return top;
    }

    private static void add(final SessionTotalsDTO totals, final SessionTokens session) {
        totals.setSessions(totals.getSessions() + 1);
        if (session.usage() != null && session.usage().hasNumber()) {
            add(totals.getTokens(), session.usage());
        } else {
            totals.setSessionsWithoutTokens(totals.getSessionsWithoutTokens() + 1);
        }
    }

    private static void add(final TokenTotalsDTO totals, final TokenUsage usage) {
        totals.setInput(sum(totals.getInput(), usage.getInput()));
        totals.setOutput(sum(totals.getOutput(), usage.getOutput()));
        totals.setCacheRead(sum(totals.getCacheRead(), usage.getCacheRead()));
        totals.setCacheWrite(sum(totals.getCacheWrite(), usage.getCacheWrite()));
        totals.setTotal(sum(sum(sum(totals.getInput(), totals.getOutput()),
                totals.getCacheRead()), totals.getCacheWrite()));
    }

    /**
     * Stays at the maximum instead of overflowing, as tools can upload any number.
     */
    private static long sum(final long total, final Long tokens) {
        if (tokens == null) {
            return total;
        }
        final long sum = total + tokens.longValue();
        return sum < 0 ? Long.MAX_VALUE : sum;
    }
}
