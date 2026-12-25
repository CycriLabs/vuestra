package com.cycrilabs.vuestra.mcp.core.projects.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * An issue with its details.
 *
 * @param businessId the identifier of the issue within its project, e.g. {@code WEB-12}
 * @param project the slug of the project of the issue
 * @param title the title of the issue
 * @param description the description of the issue, Markdown
 * @param type FEATURE, BUG, STORY or EPIC
 * @param priority URGENT, HIGH, NORMAL or LOW
 * @param status the name of the workflow state of the issue
 * @param statusCategory the category of the status: TODO, IN_PROGRESS or DONE
 * @param assignee the name of the assignee, if any
 * @param milestone the version of the milestone of the issue, if any
 * @param sprint the name of the sprint the issue is planned in, if any
 * @param startDate the start date, if any
 * @param dueDate the due date, if any
 * @param estimationMinutes the estimated effort in minutes, if any
 * @param created when the issue was created
 * @param updated when the issue was last changed
 * @param link the issue in vuestra-ui, if the UI base URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record IssueView(String businessId, String project, String title, String description,
        String type, String priority, String status, String statusCategory, String assignee,
        String milestone, String sprint, LocalDateTime startDate, LocalDateTime dueDate,
        Long estimationMinutes, Instant created, Instant updated, String link) {
}
