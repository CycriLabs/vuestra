package com.cycrilabs.vuestra.mcp.core.projects.entity;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * A project as MCP tools return it: what a model needs to pick the project for later calls.
 *
 * @param slug the identifier of the project in all other tools
 * @param title the title of the project
 * @param state the state of the project: ACTIVE, INACTIVE or ARCHIVED
 * @param link the project in vuestra-ui, if the UI base URL is configured
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProjectView(String slug, String title, String state, String link) {
}
