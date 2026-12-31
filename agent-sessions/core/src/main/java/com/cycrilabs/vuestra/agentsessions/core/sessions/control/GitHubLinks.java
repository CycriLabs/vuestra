package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;

/**
 * Reads the URLs of GitHub issues and pull requests. All spellings of the same one give the same
 * target: scheme, {@code www}, upper and lower case, a trailing slash, sub-pages such as
 * {@code /files}, query and fragment make no difference.
 * <p>
 * Temporary: the URL is the only way to identify an issue or pull request until Vuestra has
 * repositories and pull requests of its own, independent of the provider
 * (CycriLabs/vuestra-issues#115). Sessions then link to those, and reading GitHub URLs belongs to
 * the GitHub provider.
 */
final class GitHubLinks {
    private static final Pattern URL = Pattern.compile(
            "https?://(?:www\\.)?github\\.com/([a-z0-9_-]{1,100})/([a-z0-9._-]{1,100})"
                    + "/(issues|pull)/([1-9][0-9]{0,17})(?:[/?#].*)?");

    private GitHubLinks() {
    }

    /**
     * The issue or pull request the URL points to; empty for any other URL.
     */
    static Optional<LinkTarget> parse(final String url) {
        // GitHub ignores the case of owner and repository
        final Matcher matcher = URL.matcher(url.strip().toLowerCase(Locale.ROOT));
        if (!matcher.matches()) {
            return Optional.empty();
        }
        final String kind = matcher.group(3);
        return Optional.of(new LinkTarget(
                "pull".equals(kind) ? AgentSessionLinkType.GITHUB_PULL_REQUEST
                                    : AgentSessionLinkType.GITHUB_ISSUE,
                "https://github.com/%s/%s/%s/%s".formatted(matcher.group(1), matcher.group(2),
                        kind, matcher.group(4)),
                null));
    }
}
