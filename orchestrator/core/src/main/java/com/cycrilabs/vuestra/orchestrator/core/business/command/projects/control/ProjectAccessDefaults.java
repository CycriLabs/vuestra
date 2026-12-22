package com.cycrilabs.vuestra.orchestrator.core.business.command.projects.control;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessDefaults;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.projects.api.projects.entity.CreateProjectDTO;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Owner, visibility and initial entries of a new project, set on the request before the process
 * starts; values the client sent for owner and entries are replaced.
 */
public final class ProjectAccessDefaults {
    /**
     * The permission of the employees of the organization that owns a project.
     */
    public static final Permission ORGANIZATION_PERMISSION = Permission.WRITE;

    private ProjectAccessDefaults() {
    }

    /**
     * The owner is the current person, or the organization the request names, which then gets
     * {@link #ORGANIZATION_PERMISSION} and the creator {@link Permission#MANAGE}. Without a
     * visibility the project is {@link Visibility#PRIVATE}.
     *
     * @throws NoSuchEntityException
     *         if the person is not employed by the organization
     * @throws AccessDeniedException
     *         if no person is connected to the login, or the organization is archived
     */
    public static void apply(final CreateProjectDTO project, final AccessContext context) {
        final Principal owner;
        try {
            owner = AccessDefaults.owner(context, project.getOrganizationId());
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
        project.setOwnerType(owner.type());
        project.setOwnerId(owner.id());
        if (project.getVisibility() == null) {
            project.setVisibility(Visibility.PRIVATE);
        }
        project.setEntries(AccessDefaults.entries(owner, context, ORGANIZATION_PERMISSION)
                .stream()
                .map(grant -> new GrantDTO(grant.principal().type(), grant.principal().id(),
                        grant.permission()))
                .toList());
    }
}
