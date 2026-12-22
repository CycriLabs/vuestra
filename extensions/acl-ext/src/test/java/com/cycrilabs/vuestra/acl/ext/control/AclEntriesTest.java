package com.cycrilabs.vuestra.acl.ext.control;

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

import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class AclEntriesTest {
    private static final Grant ME_READS = new Grant(Principal.person(ME), Permission.READ);
    private static final Grant ME_WRITES = new Grant(Principal.person(ME), Permission.WRITE);
    private static final Grant OTHER_READS = new Grant(Principal.person(OTHER), Permission.READ);

    private final List<DocumentAcl> entries = new ArrayList<>();

    @Test
    void replacingAddsChangesAndRemovesEntries() throws DataNotFoundException {
        add(ME_READS);
        add(OTHER_READS);
        final DocumentAcl mine = entries.get(0);
        final Grant organization =
                new Grant(Principal.organization(EMPLOYEE_ORG), Permission.WRITE);

        replace(ME_WRITES, organization);

        assertThat(entries).extracting(AclEntryBase::grant)
                .containsExactly(ME_WRITES, organization);
        assertThat(entries.get(0)).isSameAs(mine);
    }

    @Test
    void principalsAreContainedOnlyOnce() {
        add(OTHER_READS);

        assertThatThrownBy(() -> replace(ME_READS, ME_WRITES))
                .isInstanceOf(InvalidAccessException.class)
                .hasMessageContaining(ME.toString());
        assertThat(entries).extracting(AclEntryBase::grant).containsExactly(OTHER_READS);
    }

    @Test
    void addedOrganizationsHaveToBeActiveOnesOfThePerson() {
        assertThatThrownBy(() -> replace(
                new Grant(Principal.organization(FOREIGN_ORG), Permission.READ)))
                .isInstanceOf(DataNotFoundException.class);
        assertThatThrownBy(() -> replace(
                new Grant(Principal.organization(ARCHIVED_ADMIN_ORG), Permission.READ)))
                .isInstanceOf(AccessDeniedException.class);
        assertThat(entries).isEmpty();
    }

    @Test
    void entriesOfOtherOrganizationsCanStay() throws DataNotFoundException {
        add(new Grant(Principal.organization(FOREIGN_ORG), Permission.READ));
        final Grant changed = new Grant(Principal.organization(FOREIGN_ORG), Permission.WRITE);

        replace(changed);

        assertThat(entries).extracting(AclEntryBase::grant).containsExactly(changed);
    }

    @Test
    void puttingReplacesThePermissionOfAnExistingEntry() {
        add(ME_READS);

        AclEntries.put(entries, ME_WRITES, this::add);
        AclEntries.put(entries, OTHER_READS, this::add);

        assertThat(entries).extracting(AclEntryBase::grant)
                .containsExactly(ME_WRITES, OTHER_READS);
    }

    private void replace(final Grant... grants) throws DataNotFoundException {
        AclEntries.replace(entries, List.of(grants), CONTEXT, this::add);
    }

    private void add(final Grant grant) {
        final DocumentAcl entry = new DocumentAcl();
        entry.apply(grant);
        entries.add(entry);
    }
}
