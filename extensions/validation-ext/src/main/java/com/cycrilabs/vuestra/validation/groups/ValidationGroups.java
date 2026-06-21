package com.cycrilabs.vuestra.validation.groups;

import jakarta.validation.groups.Default;

/**
 * Shared validation groups.
 */
public interface ValidationGroups {
    /**
     * Validation group to annotate backend services for applying all parameter constraints. Usually, field annotated
     * with this group are validated when called from the API gateway, but not when the containing class must be
     * validated in the API gateway itself. For example, <code>projects</code> may have an endpoint as follows:
     *
     * <pre>
     *     \@POST
     *     IssueDTO create(@PathParam("projectSlug") final String projectSlug,
     *             \@NotNull @Valid @ConvertGroup(to = ValidationGroups.All.class) final CreateIssueDTO issue);
     * </pre>
     *
     * All fields are validated now, even those with <code>ValidationGroups.All.class</code>. However, in the
     * <code>api-composition</code>, an endpoint looks like this:
     *
     * <pre>
     *     \@POST
     *     IssueDTO create(@PathParam("slug") final String slug, @NotNull @Valid final CreateIssueDTO issue);
     * </pre>
     *
     * Only default-group constraints are applied now. All annotated with <code>ValidationGroups.All.class</code> are
     * skipped in this case.
     */
    interface All extends Default {
    }
}
