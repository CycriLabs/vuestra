package com.cycrilabs.vuestra.acl.ext.control;

import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.CONTEXT;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.FOREIGN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ME;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.WITHOUT_PERSON;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class AccessDefaultsTest {
    @Test
    void theCurrentPersonOwnsByDefault() throws DataNotFoundException {
        assertThat(AccessDefaults.owner(CONTEXT, null)).isEqualTo(Principal.person(ME));
    }

    @Test
    void employeesMayLetTheirOrganizationOwn() throws DataNotFoundException {
        assertThat(AccessDefaults.owner(CONTEXT, EMPLOYEE_ORG))
                .isEqualTo(Principal.organization(EMPLOYEE_ORG));
    }

    @Test
    void foreignOrganizationsAreNotFound() {
        assertThatThrownBy(() -> AccessDefaults.owner(CONTEXT, FOREIGN_ORG))
                .isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void archivedOrganizationsMayNotOwn() {
        assertThatThrownBy(() -> AccessDefaults.owner(CONTEXT, ARCHIVED_ADMIN_ORG))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void loginsWithoutPersonMayNotOwn() {
        assertThatThrownBy(() -> AccessDefaults.owner(WITHOUT_PERSON, null))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void entitiesOwnedByAPersonHaveNoEntries() {
        assertThat(AccessDefaults.entries(Principal.person(ME), CONTEXT, Permission.WRITE))
                .isEmpty();
    }

    @Test
    void entitiesOwnedByAnOrganizationGetEntriesForItAndTheCreator() {
        final Principal owner = Principal.organization(EMPLOYEE_ORG);

        assertThat(AccessDefaults.entries(owner, CONTEXT, Permission.READ)).containsExactly(
                new Grant(owner, Permission.READ),
                new Grant(Principal.person(ME), Permission.MANAGE));
    }
}
