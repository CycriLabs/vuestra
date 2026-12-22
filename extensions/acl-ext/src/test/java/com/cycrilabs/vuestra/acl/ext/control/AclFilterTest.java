package com.cycrilabs.vuestra.acl.ext.control;

import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.CONTEXT;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ME;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.WITHOUT_PERSON;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

class AclFilterTest {
    @Test
    void readIncludesVisibilityAndArchivedOrganizations() {
        final AclFilter filter = AclFilter.of(CONTEXT, Permission.READ);

        assertThat(filter.unrestricted()).isFalse();
        assertThat(filter.visibleToAuthenticated()).isTrue();
        assertThat(filter.personId()).contains(ME);
        assertThat(filter.ownerOrganizationIds())
                .containsExactlyInAnyOrder(ADMIN_ORG, ARCHIVED_ADMIN_ORG);
        assertThat(filter.entryOrganizationIds()).containsExactlyInAnyOrder(ADMIN_ORG,
                EMPLOYEE_ORG, ARCHIVED_ADMIN_ORG, ARCHIVED_EMPLOYEE_ORG);
        assertThat(filter.entryPermissions()).containsExactlyInAnyOrder(Permission.values());
    }

    @Test
    void writeExcludesVisibilityAndArchivedOrganizations() {
        final AclFilter filter = AclFilter.of(CONTEXT, Permission.WRITE);

        assertThat(filter.visibleToAuthenticated()).isFalse();
        assertThat(filter.personId()).contains(ME);
        assertThat(filter.ownerOrganizationIds()).containsExactly(ADMIN_ORG);
        assertThat(filter.entryOrganizationIds())
                .containsExactlyInAnyOrder(ADMIN_ORG, EMPLOYEE_ORG);
        assertThat(filter.entryPermissions())
                .containsExactlyInAnyOrder(Permission.WRITE, Permission.MANAGE);
    }

    @Test
    void manageNeedsManageEntries() {
        assertThat(AclFilter.of(CONTEXT, Permission.MANAGE).entryPermissions())
                .containsExactly(Permission.MANAGE);
    }

    @Test
    void loginsWithoutPersonOnlyMatchVisibleEntities() {
        final AclFilter read = AclFilter.of(WITHOUT_PERSON, Permission.READ);

        assertThat(read.visibleToAuthenticated()).isTrue();
        assertThat(read.personId()).isEmpty();
        assertThat(read.matchesNothing()).isFalse();
        assertThat(AclFilter.of(WITHOUT_PERSON, Permission.WRITE).matchesNothing()).isTrue();
    }

    @Test
    void systemIsUnrestricted() {
        final AclFilter filter = AclFilter.of(AccessContext.system(), Permission.MANAGE);

        assertThat(filter.unrestricted()).isTrue();
        assertThat(filter.matchesNothing()).isFalse();
    }
}
