package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.START;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.completed;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.pullRequest;
import static com.cycrilabs.vuestra.agentsessions.core.sessions.control.Sessions.vuestraIssue;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.catchThrowableOfType;

import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatisticsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StatisticsInterval;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.AgentSession;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;
import com.cycrilabs.vuestra.service.api.common.SortOrder;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class AgentSessionValidatorTest {
    private static final String PULL_REQUEST = "https://github.com/cycrilabs/vuestra/pull/12";
    private static final UUID ISSUE = UUID.randomUUID();
    private static final Instant END = START.plusSeconds(3600);

    @Test
    void endProjectHandoffParentAndLinksAreOptional() {
        final StoreAgentSessionDTO session = completed();
        session.setEndTime(null);
        session.setLinks(null);

        assertThatCode(() -> AgentSessionValidator.validate(session)).doesNotThrowAnyException();
        assertThat(AgentSessionValidator.targets(session)).isEmpty();
    }

    @Test
    void aRunningSessionHasNoEnd() {
        final StoreAgentSessionDTO session = completed();
        session.setStatus(AgentSessionStatus.RUNNING);
        assertThat(problems(session)).containsExactly("endTime");

        session.setEndTime(null);
        assertThatCode(() -> AgentSessionValidator.validate(session)).doesNotThrowAnyException();
    }

    @Test
    void theEndIsNotBeforeTheStart() {
        final StoreAgentSessionDTO session = completed();
        session.setEndTime(session.getStartTime());
        assertThatCode(() -> AgentSessionValidator.validate(session)).doesNotThrowAnyException();

        session.setEndTime(session.getStartTime().minusSeconds(1));
        assertThat(problems(session)).containsExactly("endTime");
    }

    @Test
    void aSessionIsNotItsOwnParent() {
        final StoreAgentSessionDTO session = completed();
        session.setParentExternalId(session.getExternalId());
        assertThat(problems(session)).containsExactly("parentExternalId");
    }

    @Test
    void allProblemsAreReported() {
        final StoreAgentSessionDTO session =
                completed(pullRequest(PULL_REQUEST), pullRequest("https://example.org"));
        session.setParentExternalId(session.getExternalId());
        assertThat(problems(session)).containsExactly("parentExternalId", "links[1]");
    }

    static Stream<AgentSessionLinkDTO> invalidLinks() {
        return Stream.of(
                pullRequest(null),
                pullRequest("https://github.com/cycrilabs/vuestra/issues/12"),
                new AgentSessionLinkDTO(AgentSessionLinkType.GITHUB_ISSUE, PULL_REQUEST, null),
                new AgentSessionLinkDTO(AgentSessionLinkType.GITHUB_PULL_REQUEST, PULL_REQUEST,
                        ISSUE),
                vuestraIssue(null),
                new AgentSessionLinkDTO(AgentSessionLinkType.VUESTRA_ISSUE, PULL_REQUEST, ISSUE));
    }

    @ParameterizedTest
    @MethodSource("invalidLinks")
    void theTargetOfALinkFitsItsType(final AgentSessionLinkDTO link) {
        assertThat(problems(completed(link))).containsExactly("links[0]");
    }

    @Test
    void theSameTargetIsStoredOnce() {
        assertThat(AgentSessionValidator.targets(completed(pullRequest(PULL_REQUEST),
                vuestraIssue(ISSUE), pullRequest(PULL_REQUEST + "/files"), vuestraIssue(ISSUE))))
                .containsExactly(new LinkTarget(AgentSessionLinkType.GITHUB_PULL_REQUEST,
                        PULL_REQUEST, null), LinkTarget.vuestraIssue(ISSUE));
    }

    @Test
    void theLinkFilterTakesAnUrlOrAnIssueId() {
        assertThat(AgentSessionValidator.linkFilter(linkedTo(PULL_REQUEST + "/commits#x")))
                .contains(new LinkTarget(AgentSessionLinkType.GITHUB_PULL_REQUEST, PULL_REQUEST,
                        null));
        assertThat(AgentSessionValidator.linkFilter(linkedTo(ISSUE.toString())))
                .contains(LinkTarget.vuestraIssue(ISSUE));
        assertThat(AgentSessionValidator.linkFilter(linkedTo(null))).isEmpty();
        assertThat(AgentSessionValidator.linkFilter(linkedTo(" "))).isEmpty();
        assertThatThrownBy(() -> AgentSessionValidator.linkFilter(linkedTo("https://example.org")))
                .isInstanceOf(InvalidAgentSessionException.class)
                .hasMessageContaining("https://example.org");
    }

    @Test
    void sessionsAreSortedByKnownFieldsOnly() {
        assertThatCode(() -> AgentSessionValidator.validateSort(sortedBy("startTime")))
                .doesNotThrowAnyException();
        assertThatCode(() -> AgentSessionValidator.validateSort(sortedBy("totalTokens")))
                .doesNotThrowAnyException();
        assertThatThrownBy(() -> AgentSessionValidator.validateSort(sortedBy("aclEntries")))
                .isInstanceOf(InvalidAgentSessionException.class);
    }

    @Test
    void theSortFieldsAreAttributesOfTheEntity() {
        assertThat(AgentSessionValidator.SORT_FIELDS).allSatisfy(field ->
                assertThatCode(() -> AgentSession.class.getMethod(
                        "get" + field.substring(0, 1).toUpperCase() + field.substring(1)))
                        .doesNotThrowAnyException());
    }

    @Test
    void statisticsAreByDayInUtcByDefault() {
        final StatisticsPeriod expected =
                new StatisticsPeriod(START, END, StatisticsInterval.DAY, ZoneId.of("UTC"));

        assertThat(AgentSessionValidator.statisticsPeriod(statistics(START, END, null, null)))
                .isEqualTo(expected);
        assertThat(AgentSessionValidator.statisticsPeriod(statistics(START, END, " ", "")))
                .isEqualTo(expected);
        assertThat(AgentSessionValidator.statisticsPeriod(
                statistics(START, END, "WEEK", "Europe/Berlin")))
                .isEqualTo(new StatisticsPeriod(START, END, StatisticsInterval.WEEK,
                        ZoneId.of("Europe/Berlin")));
    }

    @Test
    void statisticsNeedAPeriodThatEndsAfterItsStart() {
        assertThat(problems(statistics(null, END, null, null))).containsExactly("startedFrom");
        assertThat(problems(statistics(START, null, null, null))).containsExactly("startedTo");
        assertThat(problems(statistics(START, START, null, null))).containsExactly("startedTo");
        assertThat(problems(statistics(END, START, null, null))).containsExactly("startedTo");
    }

    @Test
    void statisticsNeedAKnownIntervalAndTimeZone() {
        assertThat(problems(statistics(START, END, "MONTH", "Europe/Atlantis")))
                .containsExactly("interval", "timeZone");
        // an offset is no time zone with its changes of summer time
        assertThat(problems(statistics(START, END, null, "+01:00"))).containsExactly("timeZone");
    }

    @Test
    void statisticsCoverAtMost366LocalDays() {
        // 2026-01-01 to 2027-01-01 in Berlin, both included
        final Instant from = Instant.parse("2025-12-31T23:00:00Z");
        final Instant to = Instant.parse("2027-01-01T23:00:00Z");

        assertThat(AgentSessionValidator.statisticsPeriod(
                statistics(from, to, null, "Europe/Berlin")).days()).isEqualTo(366);
        assertThat(problems(statistics(from, to.plusMillis(1), null, "Europe/Berlin")))
                .containsExactly("startedTo");
        // the same hours touch one more day in UTC
        assertThat(problems(statistics(from, to, null, null))).containsExactly("startedTo");
    }

    private static AgentSessionStatisticsRequestDTO statistics(final Instant from,
            final Instant to, final String interval, final String timeZone) {
        return AgentSessionStatisticsRequestDTO.builder()
                .startedFrom(from)
                .startedTo(to)
                .interval(interval)
                .timeZone(timeZone)
                .build();
    }

    private static List<String> problems(final AgentSessionStatisticsRequestDTO request) {
        return problems(() -> AgentSessionValidator.statisticsPeriod(request));
    }

    private static List<String> problems(final StoreAgentSessionDTO session) {
        return problems(() -> AgentSessionValidator.validate(session));
    }

    private static List<String> problems(final ThrowingCallable check) {
        return catchThrowableOfType(InvalidAgentSessionException.class, check)
                .getDetails().stream()
                .map(APIErrorDetailDTO::getSource)
                .toList();
    }

    private static AgentSessionsRequestDTO linkedTo(final String link) {
        return AgentSessionsRequestDTO.builder().link(link).build();
    }

    private static AgentSessionsRequestDTO sortedBy(final String field) {
        return AgentSessionsRequestDTO.builder()
                .sort(List.of(SortRequestDTO.builder().field(field).order(SortOrder.ASC).build()))
                .build();
    }
}
