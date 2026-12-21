package com.cycrilabs.vuestra.mcp.core.projects.entity;

import java.util.List;

/**
 * The result of {@code search_issues}.
 *
 * @param issues the matching issues, newest first
 * @param total the number of matching issues, which may exceed the listed ones
 */
public record IssuesView(List<IssueSummaryView> issues, long total) {
}
