package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.CreateAccountDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.control.AccessDefaults;
import com.cycrilabs.vuestra.acl.ext.dto.GrantDTO;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

/**
 * Owner, visibility and initial entries of a new account, set on the request before the process
 * starts; values the client sent for owner and entries are replaced.
 */
public final class AccountAccessDefaults {
    /**
     * The permission of the employees of the organization that owns an account.
     */
    public static final Permission ORGANIZATION_PERMISSION = Permission.READ;

    private AccountAccessDefaults() {
    }

    /**
     * The owner is the current person, or the organization the request names, which then gets
     * {@link #ORGANIZATION_PERMISSION} and the creator {@link Permission#MANAGE}. Without a
     * visibility the account is {@link Visibility#PRIVATE}.
     *
     * @throws NoSuchEntityException
     *         if the person is not employed by the organization
     * @throws AccessDeniedException
     *         if no person is connected to the login, or the organization is archived
     */
    public static void apply(final CreateAccountDTO account, final AccessContext context) {
        final Principal owner;
        try {
            owner = AccessDefaults.owner(context, account.getOrganizationId());
        } catch (final DataNotFoundException e) {
            throw new NoSuchEntityException(e.getMessage());
        }
        account.setOwnerType(owner.type());
        account.setOwnerId(owner.id());
        if (account.getVisibility() == null) {
            account.setVisibility(Visibility.PRIVATE);
        }
        account.setEntries(AccessDefaults.entries(owner, context, ORGANIZATION_PERMISSION)
                .stream()
                .map(grant -> new GrantDTO(grant.principal().type(), grant.principal().id(),
                        grant.permission()))
                .toList());
    }
}
