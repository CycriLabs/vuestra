package com.cycrilabs.vuestra.acl.ext.control;

import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.CONTEXT;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.FOREIGN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ME;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.OTHER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class OwnershipTransferTest {
    private static final Principal OWNER = Principal.person(ME);
    private static final Principal ORGANIZATION = Principal.organization(ADMIN_ORG);

    @Test
    void aPersonAsPreviousOwnerKeepsManage() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.organization(EMPLOYEE_ORG), CONTEXT))
                .contains(new Grant(OWNER, Permission.MANAGE));
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.person(OTHER), CONTEXT))
                .contains(new Grant(OWNER, Permission.MANAGE));
    }

    @Test
    void aPersonAsPreviousOwnerKeepsManageIfSomebodyElseTransfers() throws DataNotFoundException {
        final Principal other = Principal.person(OTHER);

        assertThat(OwnershipTransfer.transfer(other, Permission.MANAGE,
                Principal.organization(EMPLOYEE_ORG), CONTEXT))
                .contains(new Grant(other, Permission.MANAGE));
        assertThat(OwnershipTransfer.transfer(other, Permission.MANAGE, OWNER, CONTEXT))
                .contains(new Grant(other, Permission.MANAGE));
    }

    @Test
    void thePersonWhoTransfersKeepsManageInsteadOfAnOrganization() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(ORGANIZATION, Permission.MANAGE,
                Principal.person(OTHER), CONTEXT))
                .contains(new Grant(Principal.person(ME), Permission.MANAGE));
        assertThat(OwnershipTransfer.transfer(ORGANIZATION, Permission.MANAGE,
                Principal.organization(EMPLOYEE_ORG), CONTEXT))
                .contains(new Grant(Principal.person(ME), Permission.MANAGE));
    }

    @Test
    void transferringFromAnOrganizationToOneselfNeedsNoEntry() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(ORGANIZATION, Permission.MANAGE,
                Principal.person(ME), CONTEXT)).isEmpty();
    }

    @Test
    void withoutAPersonOnlyAPersonAsPreviousOwnerKeepsManage() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(ORGANIZATION, Permission.MANAGE,
                Principal.person(OTHER), AccessContext.system())).isEmpty();
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.person(OTHER), AccessContext.system()))
                .contains(new Grant(OWNER, Permission.MANAGE));
    }

    @Test
    void transferringToTheOwnerChangesNothing() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE, OWNER, CONTEXT))
                .isEmpty();
        assertThat(OwnershipTransfer.transfer(ORGANIZATION, Permission.MANAGE, ORGANIZATION,
                CONTEXT)).isEmpty();
    }

    @Test
    void entitiesWithoutOwnerGetNoEntry() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(null, Permission.MANAGE, OWNER, CONTEXT))
                .isEmpty();
        assertThat(OwnershipTransfer.transfer(null, Permission.MANAGE,
                Principal.person(OTHER), CONTEXT)).isEmpty();
    }

    @Test
    void existingEntriesStayAndTheOneOfThePersonIsRaised() throws DataNotFoundException {
        final List<DocumentAcl> entries = new ArrayList<>(List.of(
                entry(new Grant(ORGANIZATION, Permission.WRITE)),
                entry(new Grant(Principal.person(ME), Permission.READ))));

        OwnershipTransfer.transfer(ORGANIZATION, Permission.MANAGE, Principal.person(OTHER),
                CONTEXT).ifPresent(grant -> AclEntries.put(entries, grant,
                added -> entries.add(entry(added))));

        assertThat(entries).extracting(AclEntryBase::grant).containsExactly(
                new Grant(ORGANIZATION, Permission.WRITE),
                new Grant(Principal.person(ME), Permission.MANAGE));
    }

    @Test
    void transferringRequiresManage() {
        assertThatThrownBy(() -> OwnershipTransfer.transfer(Principal.person(OTHER),
                Permission.WRITE, Principal.person(ME), CONTEXT))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void organizationsHaveToBeActiveOnesOfThePerson() {
        assertThatThrownBy(() -> OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.organization(FOREIGN_ORG), CONTEXT))
                .isInstanceOf(DataNotFoundException.class);
        assertThatThrownBy(() -> OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.organization(ARCHIVED_ADMIN_ORG), CONTEXT))
                .isInstanceOf(AccessDeniedException.class);
    }

    private static DocumentAcl entry(final Grant grant) {
        final DocumentAcl entry = new DocumentAcl();
        entry.apply(grant);
        return entry;
    }
}
