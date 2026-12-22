package com.cycrilabs.vuestra.acl.ext.control;

import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.CONTEXT;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.FOREIGN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ME;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.OTHER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class OwnershipTransferTest {
    private static final Principal OWNER = Principal.person(ME);

    @Test
    void thePreviousOwnerKeepsManage() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.organization(EMPLOYEE_ORG), CONTEXT))
                .contains(new Grant(OWNER, Permission.MANAGE));
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE,
                Principal.person(OTHER), CONTEXT))
                .contains(new Grant(OWNER, Permission.MANAGE));
    }

    @Test
    void transferringToTheOwnerChangesNothing() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(OWNER, Permission.MANAGE, OWNER, CONTEXT))
                .isEmpty();
    }

    @Test
    void entitiesWithoutOwnerGetNoEntryForAPreviousOne() throws DataNotFoundException {
        assertThat(OwnershipTransfer.transfer(null, Permission.MANAGE, OWNER, CONTEXT))
                .isEmpty();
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
}
