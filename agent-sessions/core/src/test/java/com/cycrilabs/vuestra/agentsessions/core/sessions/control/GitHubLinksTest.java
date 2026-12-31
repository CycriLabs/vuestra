package com.cycrilabs.vuestra.agentsessions.core.sessions.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.AgentSessionLinkType;
import com.cycrilabs.vuestra.agentsessions.core.sessions.entity.LinkTarget;

class GitHubLinksTest {
    private static final LinkTarget PULL_REQUEST = new LinkTarget(
            AgentSessionLinkType.GITHUB_PULL_REQUEST,
            "https://github.com/cycrilabs/vuestra/pull/12", null);

    @ParameterizedTest
    @ValueSource(strings = {
            "https://github.com/cycrilabs/vuestra/pull/12",
            "https://github.com/CycriLabs/Vuestra/pull/12",
            "https://github.com/cycrilabs/vuestra/pull/12/",
            "https://github.com/cycrilabs/vuestra/pull/12/files",
            "https://github.com/cycrilabs/vuestra/pull/12/files/abc123..def456?w=1#diff-1",
            "https://github.com/cycrilabs/vuestra/pull/12?notification_referrer_id=1",
            "https://github.com/cycrilabs/vuestra/pull/12#issuecomment-99",
            "http://www.github.com/cycrilabs/vuestra/pull/12",
            "  https://github.com/cycrilabs/vuestra/pull/12\n"
    })
    void allSpellingsOfAPullRequestAreTheSame(final String url) {
        assertThat(GitHubLinks.parse(url)).contains(PULL_REQUEST);
    }

    @Test
    void issuesAndOtherNumbersAreDifferent() {
        assertThat(GitHubLinks.parse("https://github.com/cycrilabs/vuestra/issues/12"))
                .contains(new LinkTarget(AgentSessionLinkType.GITHUB_ISSUE,
                        "https://github.com/cycrilabs/vuestra/issues/12", null));
        assertThat(GitHubLinks.parse("https://github.com/cycrilabs/vuestra/pull/123"))
                .isPresent().get().isNotEqualTo(PULL_REQUEST);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "github.com/cycrilabs/vuestra/pull/12",
            "https://github.com/cycrilabs/vuestra",
            "https://github.com/cycrilabs/vuestra/pulls",
            "https://github.com/cycrilabs/vuestra/pull/",
            "https://github.com/cycrilabs/vuestra/pull/12abc",
            "https://github.com/cycrilabs/vuestra/pull/0",
            "https://github.com/cycrilabs/vuestra/commit/12",
            "https://github.com.example.org/cycrilabs/vuestra/pull/12",
            "https://example.org/https://github.com/cycrilabs/vuestra/pull/12",
            "https://user@github.com/cycrilabs/vuestra/pull/12",
            "javascript:alert(1)//https://github.com/cycrilabs/vuestra/pull/12"
    })
    void otherUrlsAreRejected(final String url) {
        assertThat(GitHubLinks.parse(url)).isEmpty();
    }
}
