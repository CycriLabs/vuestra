package com.cycrilabs.vuestra.mcp.core.agentsessions.entity;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * The work a session belongs to.
 *
 * @param type GITHUB_ISSUE, GITHUB_PULL_REQUEST or VUESTRA_ISSUE
 * @param project the slug of the project of a Vuestra issue
 * @param issue the identifier of a Vuestra issue within its project, e.g. {@code WEB-12}
 * @param title the title of a Vuestra issue
 * @param url the issue or pull request on GitHub, or the Vuestra issue in vuestra-ui if the UI base
 *         URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record SessionLinkView(String type, String project, String issue, String title,
        String url) {
}
