package com.cycrilabs.vuestra.mcp.core.projects.entity;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * An issue in a list of issues.
 *
 * @param businessId the identifier of the issue within its project, e.g. {@code WEB-12}
 * @param project the slug of the project of the issue
 * @param title the title of the issue
 * @param type FEATURE, BUG, STORY or EPIC
 * @param priority URGENT, HIGH, NORMAL or LOW
 * @param status the name of the workflow state of the issue
 * @param statusCategory the category of the status: TODO, IN_PROGRESS or DONE
 * @param assignee the name of the assignee, if any
 * @param link the issue in vuestra-ui, if the UI base URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IssueSummaryView(String businessId, String project, String title, String type,
        String priority, String status, String statusCategory, String assignee, String link) {
}
