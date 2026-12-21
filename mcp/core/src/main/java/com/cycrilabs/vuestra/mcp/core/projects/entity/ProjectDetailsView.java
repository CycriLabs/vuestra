package com.cycrilabs.vuestra.mcp.core.projects.entity;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A project with the names the issue tools accept for it.
 *
 * @param slug the identifier of the project in all other tools
 * @param title the title of the project
 * @param state the state of the project: ACTIVE, INACTIVE or ARCHIVED
 * @param description the description of the project, if any
 * @param statuses the workflow states issues of the project can be in, in workflow order
 * @param milestones the milestones of the project
 * @param sprints the sprints of the project, if it uses Scrum
 * @param link the project in vuestra-ui, if the UI base URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProjectDetailsView(String slug, String title, String state, String description,
        List<Status> statuses, List<Milestone> milestones, List<Sprint> sprints, String link) {
    /**
     * @param name the name to pass as status
     * @param category TODO, IN_PROGRESS or DONE
     */
    public record Status(String name, String category) {
    }

    /**
     * @param name the version to pass as milestone
     * @param dueDate the due date, if any
     * @param closed whether the milestone is closed
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Milestone(String name, LocalDate dueDate, boolean closed) {
    }

    /**
     * @param name the name of the sprint
     * @param state PLANNED, ACTIVE or COMPLETED
     * @param startDate the start date, if any
     * @param endDate the end date, if any
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Sprint(String name, String state, LocalDate startDate, LocalDate endDate) {
    }
}
