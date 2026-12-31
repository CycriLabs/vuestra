package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException.detail;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionStatus;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionsRequestDTO;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.StoreAgentSessionDTO;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;
import com.cycrilabs.vuestra.service.api.common.SortRequestDTO;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

/**
 * The rules of sessions and session queries that bean validation does not cover.
 */
final class AgentSessionValidator {
    /**
     * The sort fields of the API, named like the attributes of the entity.
     */
    static final Set<String> SORT_FIELDS = Set.of("title", "tool", "agentRole", "repository",
            "branch", "model", "status", "startTime", "endTime", "created", "updated");

    private AgentSessionValidator() {
    }

    /**
     * Check a session to store.
     *
     * @throws InvalidAgentSessionException
     *         with all problems found
     */
    static void validate(final StoreAgentSessionDTO session) {
        final List<APIErrorDetailDTO> problems = new ArrayList<>();
        if (session.getEndTime() != null) {
            if (session.getStatus() == AgentSessionStatus.RUNNING) {
                problems.add(detail("endTime", "A running session has no end."));
            }
            if (session.getEndTime().isBefore(session.getStartTime())) {
                problems.add(detail("endTime", "The session ends before it starts."));
            }
        }
        if (session.getExternalId().equals(session.getParentExternalId())) {
            problems.add(detail("parentExternalId", "A session cannot be its own parent."));
        }
        final List<AgentSessionLinkDTO> links = links(session);
        for (int i = 0; i < links.size(); i++) {
            if (target(links.get(i)).isEmpty()) {
                problems.add(detail("links[" + i + "]", rule(links.get(i).getType())));
            }
        }
        if (!problems.isEmpty()) {
            throw new InvalidAgentSessionException(problems);
        }
    }

    /**
     * The targets of the links of a valid session, without duplicates.
     */
    static List<LinkTarget> targets(final StoreAgentSessionDTO session) {
        return links(session).stream()
                .map(AgentSessionValidator::target)
                .flatMap(Optional::stream)
                .distinct()
                .toList();
    }

    /**
     * The target of the link filter; empty without a filter.
     *
     * @throws InvalidAgentSessionException
     *         if it is neither the URL of a GitHub issue or pull request nor an ID
     */
    static Optional<LinkTarget> linkFilter(final AgentSessionsRequestDTO request) {
        final String link = request.getLink();
        if (link == null || link.isBlank()) {
            return Optional.empty();
        }
        return Optional.of(GitHubLinks.parse(link)
                .or(() -> issueId(link))
                .orElseThrow(() -> new InvalidAgentSessionException("link", MessageFormat.format(
                        "\"{0}\" is neither the URL of a GitHub issue or pull request nor the ID "
                                + "of an issue.", link))));
    }

    /**
     * @throws InvalidAgentSessionException
     *         if a sort field is unknown
     */
    static void validateSort(final AgentSessionsRequestDTO request) {
        if (request.getSort() == null) {
            return;
        }
        for (final SortRequestDTO sort : request.getSort()) {
            if (sort.getField() == null || !SORT_FIELDS.contains(sort.getField())) {
                throw new InvalidAgentSessionException("$sort", MessageFormat.format(
                        "Agent sessions cannot be sorted by \"{0}\".", sort.getField()));
            }
        }
    }

    private static List<AgentSessionLinkDTO> links(final StoreAgentSessionDTO session) {
        return session.getLinks() == null ? List.of() : session.getLinks();
    }

    private static Optional<LinkTarget> target(final AgentSessionLinkDTO link) {
        if (link.getType() == AgentSessionLinkType.VUESTRA_ISSUE) {
            return link.getUrl() == null
                   ? Optional.ofNullable(link.getIssueId()).map(LinkTarget::vuestraIssue)
                   : Optional.empty();
        }
        if (link.getUrl() == null || link.getIssueId() != null) {
            return Optional.empty();
        }
        return GitHubLinks.parse(link.getUrl()).filter(target -> target.type() == link.getType());
    }

    private static String rule(final AgentSessionLinkType type) {
        return switch (type) {
            case GITHUB_ISSUE -> "The link needs only the URL of a GitHub issue, e.g. "
                    + "https://github.com/owner/repository/issues/1.";
            case GITHUB_PULL_REQUEST -> "The link needs only the URL of a GitHub pull request, "
                    + "e.g. https://github.com/owner/repository/pull/1.";
            case VUESTRA_ISSUE -> "The link needs only the issueId of a Vuestra issue.";
        };
    }

    private static Optional<LinkTarget> issueId(final String link) {
        try {
            return Optional.of(LinkTarget.vuestraIssue(UUID.fromString(link.strip())));
        } catch (final IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
