package com.cycrilabs.vuestra.mcp.core.projects.boundary;

import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.mcp.core.infrastructure.McpTools;
import com.cycrilabs.vuestra.mcp.core.infrastructure.UiLinks;
import com.cycrilabs.vuestra.mcp.core.projects.entity.ProjectView;
import com.cycrilabs.vuestra.mcp.core.projects.entity.ProjectsView;
import com.cycrilabs.vuestra.orchestrator.api.business.query.projects.boundary.ProjectsQueryService;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectDTO;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectState;
import com.cycrilabs.vuestra.projects.api.projects.entity.ProjectsRequestDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

import io.quarkiverse.mcp.server.Tool;
import io.quarkiverse.mcp.server.ToolArg;

@McpTools
@RequiredArgsConstructor
@ApplicationScoped
public class ProjectTools {
    private static final int MAX_PROJECTS = 200;

    private final ProjectsQueryService projectsQueryService;
    private final UiLinks uiLinks;

    @Tool(
            name = "list_projects",
            description = """
                    Lists the projects in vuestra. Use it to find the slug of a project the user \
                    names; all other project and issue tools identify projects by slug. Archived \
                    projects are left out unless requested.""",
            annotations = @Tool.Annotations(readOnlyHint = true, destructiveHint = false,
                    idempotentHint = true, openWorldHint = false)
    )
    public ProjectsView listProjects(
            @ToolArg(description = "Only projects whose title contains this text, case ignored",
                    required = false) final String title,
            @ToolArg(description = "Also list archived projects", defaultValue = "false")
            final boolean includeArchived) {
        final ProjectsRequestDTO request = ProjectsRequestDTO.builder()
                .top(MAX_PROJECTS)
                .title(title == null || title.isBlank() ? null : title.strip())
                .states(includeArchived ? null : Set.of(ProjectState.ACTIVE.name(),
                        ProjectState.INACTIVE.name()))
                .build();
        final ListDTO<ProjectDTO> projects = projectsQueryService.read(request);
        return new ProjectsView(projects.getData().stream().map(this::toView).toList(),
                projects.getMeta().getTotalCount());
    }

    private ProjectView toView(final ProjectDTO project) {
        return new ProjectView(project.getSlug(), project.getTitle(),
                project.getState() == null ? null : project.getState().name(),
                uiLinks.project(project.getSlug()));
    }
}
