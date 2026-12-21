package com.cycrilabs.vuestra.mcp.core.projects.entity;

import java.util.List;

/**
 * The result of {@code list_projects}. A single object instead of a list, so the tool result is
 * one JSON text and not one content block per project.
 *
 * @param projects the matching projects, newest first
 * @param total the number of matching projects, which may exceed the listed ones
 */
public record ProjectsView(List<ProjectView> projects, long total) {
}
