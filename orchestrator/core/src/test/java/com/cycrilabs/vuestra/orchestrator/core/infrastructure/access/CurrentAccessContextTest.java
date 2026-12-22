package com.cycrilabs.vuestra.orchestrator.core.infrastructure.access;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;

class CurrentAccessContextTest {
    private static final UUID PERSON = UUID.randomUUID();

    private static OrganizationDTO organization(final OrganizationRole role,
            final PersonStatus status) {
        final OrganizationDTO organization = new OrganizationDTO();
        organization.setId(UUID.randomUUID());
        organization.setMyRole(role);
        organization.setStatus(status);
        return organization;
    }

    @Test
    void ownersAndAdminsAdministerAndArchivedOrganizationsAreInactive() {
        final OrganizationDTO owner = organization(OrganizationRole.OWNER, PersonStatus.ACTIVE);
        final OrganizationDTO admin = organization(OrganizationRole.ADMIN, PersonStatus.ARCHIVED);
        final OrganizationDTO employee =
                organization(OrganizationRole.EMPLOYEE, PersonStatus.ACTIVE);

        final AccessContext context =
                CurrentAccessContext.of(PERSON, List.of(owner, admin, employee));

        assertThat(context.isSystem()).isFalse();
        assertThat(context.personId()).contains(PERSON);
        assertThat(context.organizations()).containsExactlyInAnyOrder(
                new OrganizationMembership(owner.getId(), true, true),
                new OrganizationMembership(admin.getId(), true, false),
                new OrganizationMembership(employee.getId(), false, true));
    }
}
