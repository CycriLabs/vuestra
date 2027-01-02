package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.SessionGroupTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.SessionIntervalTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.SessionTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StatisticsInterval;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TokenTotalsDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.TopSessionDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.SessionTokens;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.TokenUsage;

class AgentSessionStatisticsTest {
    private static final Instant MONDAY = Instant.parse("2026-11-02T09:00:00Z");
    private static final Instant WEDNESDAY = Instant.parse("2026-11-04T10:30:00Z");
    private static final StatisticsPeriod PERIOD = new StatisticsPeriod(
            Instant.parse("2026-11-01T23:00:00Z"), Instant.parse("2026-11-04T23:00:00Z"),
            StatisticsInterval.DAY, ZoneId.of("Europe/Berlin"));

    @Test
    void allPartsHaveTheSameSums() {
        final AgentSessionStatisticsDTO statistics = statistics(
                new SessionTokens(MONDAY, "implementer", "example/shop", "model-a",
                        usage(1000L, 2000L, 50000L, 7000L)),
                new SessionTokens(WEDNESDAY, "reviewer", "example/shop", "model-b",
                        usage(500L, 1500L, 20000L, 3000L)),
                new SessionTokens(WEDNESDAY, null, "example/docs", null, null));

        assertThat(statistics.getInterval()).isEqualTo(StatisticsInterval.DAY);
        assertThat(statistics.getTimeZone()).isEqualTo("Europe/Berlin");
        assertThat(statistics.getTotals()).usingRecursiveComparison()
                .isEqualTo(totals(3, 1, tokens(1500, 3500, 70000, 10000, 85000)));
        assertThat(statistics.getOverTime())
                .extracting(SessionIntervalTotalsDTO::getStart, SessionTotalsDTO::getSessions,
                        SessionTotalsDTO::getSessionsWithoutTokens,
                        day -> day.getTokens().getTotal())
                .containsExactly(tuple(LocalDate.parse("2026-11-02"), 1L, 0L, 60000L),
                        tuple(LocalDate.parse("2026-11-03"), 0L, 0L, 0L),
                        tuple(LocalDate.parse("2026-11-04"), 2L, 1L, 25000L));
        assertThat(statistics.getByRole()).extracting(SessionGroupTotalsDTO::getValue)
                .containsExactly("implementer", "reviewer", null);
        assertThat(statistics.getByRepository())
                .extracting(SessionGroupTotalsDTO::getValue, SessionTotalsDTO::getSessions)
                .containsExactly(tuple("example/shop", 2L), tuple("example/docs", 1L));
        assertThat(statistics.getByModel()).extracting(SessionGroupTotalsDTO::getValue)
                .containsExactly("model-a", "model-b", null);
        assertThat(List.of(statistics.getOverTime(), statistics.getByRole(),
                statistics.getByRepository(), statistics.getByModel()))
                .allSatisfy(part -> assertThat(sum(part)).usingRecursiveComparison()
                        .isEqualTo(statistics.getTotals()));
    }

    @Test
    void everyDayIsThereWithoutSessions() {
        final AgentSessionStatisticsDTO statistics = statistics();

        assertThat(statistics.getTotals()).usingRecursiveComparison()
                .isEqualTo(new SessionTotalsDTO());
        assertThat(statistics.getOverTime()).extracting(SessionIntervalTotalsDTO::getStart)
                .containsExactly(LocalDate.parse("2026-11-02"), LocalDate.parse("2026-11-03"),
                        LocalDate.parse("2026-11-04"));
        assertThat(statistics.getByRole()).isEmpty();
        assertThat(statistics.getByRepository()).isEmpty();
        assertThat(statistics.getByModel()).isEmpty();
        assertThat(statistics.getTopSessions()).isEmpty();
    }

    @Test
    void aMissingNumberCountsAsZeroAndZeroIsANumber() {
        final SessionTotalsDTO totals = statistics(
                model("a", usage(null, 5L, null, null)),
                model("a", usage(0L, null, null, null)),
                model("a", usage(null, null, null, null)),
                model("a", null)).getTotals();

        assertThat(totals).usingRecursiveComparison()
                .isEqualTo(totals(4, 2, tokens(0, 5, 0, 0, 5)));
    }

    @Test
    void groupsAreOrderedByTokensThenSessionsThenValue() {
        assertThat(statistics(
                model(null, null), model("d", null), model("c", null),
                model("b", null), model("b", null),
                model("a", usage(1L, null, null, null))).getByModel())
                .extracting(SessionGroupTotalsDTO::getValue)
                .containsExactly("a", "b", "c", "d", null);
    }

    @Test
    void repositoriesIgnoreCaseAndShowTheLatestSpelling() {
        final SessionTokens latest =
                new SessionTokens(WEDNESDAY, null, "Example/Shop", null, null);
        final SessionTokens earlier =
                new SessionTokens(MONDAY, null, "example/shop", null, null);

        assertThat(List.of(statistics(latest, earlier), statistics(earlier, latest)))
                .allSatisfy(statistics -> assertThat(statistics.getByRepository())
                        .extracting(SessionGroupTotalsDTO::getValue,
                                SessionTotalsDTO::getSessions)
                        .containsExactly(tuple("Example/Shop", 2L)));
    }

    @Test
    void hugeNumbersDoNotOverflow() {
        final TokenTotalsDTO tokens = statistics(
                model("a", usage(Long.MAX_VALUE, 1L, null, null)),
                model("a", usage(1L, null, null, null))).getTotals().getTokens();

        assertThat(tokens).usingRecursiveComparison()
                .isEqualTo(tokens(Long.MAX_VALUE, 1, 0, 0, Long.MAX_VALUE));
    }

    @Test
    void topSessionsKeepTheirOrderAndCountMissingNumbersAsZero() {
        final AgentSession session = new AgentSession();
        session.setId(UUID.randomUUID());
        session.setTitle("Add a login page");
        session.setModel("model-a");
        session.setStartTime(MONDAY);
        session.setTokenUsage(usage(3L, null, 4L, null));
        final AgentSession second = new AgentSession();
        second.setTokenUsage(usage(1L, null, null, null));

        final List<TopSessionDTO> top =
                AgentSessionStatistics.of(PERIOD, List.of(), List.of(session, second))
                        .getTopSessions();

        assertThat(top).extracting(entry -> entry.getTokens().getTotal()).containsExactly(7L, 1L);
        assertThat(top.getFirst()).extracting(TopSessionDTO::getId, TopSessionDTO::getTitle,
                        TopSessionDTO::getAgentRole, TopSessionDTO::getRepository,
                        TopSessionDTO::getModel, TopSessionDTO::getStartTime)
                .containsExactly(session.getId(), "Add a login page", null, null, "model-a",
                        MONDAY);
        assertThat(top.getFirst().getTokens()).usingRecursiveComparison()
                .isEqualTo(tokens(3, 0, 4, 0, 7));
    }

    private static AgentSessionStatisticsDTO statistics(final SessionTokens... sessions) {
        return AgentSessionStatistics.of(PERIOD, List.of(sessions), List.of());
    }

    private static SessionTokens model(final String model, final TokenUsage usage) {
        return new SessionTokens(MONDAY, null, null, model, usage);
    }

    private static TokenUsage usage(final Long input, final Long output, final Long cacheRead,
            final Long cacheWrite) {
        final TokenUsage usage = new TokenUsage();
        usage.setInput(input);
        usage.setOutput(output);
        usage.setCacheRead(cacheRead);
        usage.setCacheWrite(cacheWrite);
        return usage;
    }

    private static SessionTotalsDTO sum(final List<? extends SessionTotalsDTO> parts) {
        return totals(parts.stream().mapToLong(SessionTotalsDTO::getSessions).sum(),
                parts.stream().mapToLong(SessionTotalsDTO::getSessionsWithoutTokens).sum(),
                tokens(parts.stream().mapToLong(part -> part.getTokens().getInput()).sum(),
                        parts.stream().mapToLong(part -> part.getTokens().getOutput()).sum(),
                        parts.stream().mapToLong(part -> part.getTokens().getCacheRead()).sum(),
                        parts.stream().mapToLong(part -> part.getTokens().getCacheWrite()).sum(),
                        parts.stream().mapToLong(part -> part.getTokens().getTotal()).sum()));
    }

    private static SessionTotalsDTO totals(final long sessions, final long withoutTokens,
            final TokenTotalsDTO tokens) {
        final SessionTotalsDTO totals = new SessionTotalsDTO();
        totals.setSessions(sessions);
        totals.setSessionsWithoutTokens(withoutTokens);
        totals.setTokens(tokens);
        return totals;
    }

    private static TokenTotalsDTO tokens(final long input, final long output,
            final long cacheRead, final long cacheWrite, final long total) {
        final TokenTotalsDTO tokens = new TokenTotalsDTO();
        tokens.setInput(input);
        tokens.setOutput(output);
        tokens.setCacheRead(cacheRead);
        tokens.setCacheWrite(cacheWrite);
        tokens.setTotal(total);
        return tokens;
    }
}
