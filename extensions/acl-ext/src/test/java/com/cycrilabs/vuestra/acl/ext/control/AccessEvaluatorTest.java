package com.cycrilabs.vuestra.acl.ext.control;

import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_ADMIN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ARCHIVED_EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.CONTEXT;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.EMPLOYEE_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.FOREIGN_ORG;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.ME;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.OTHER;
import static com.cycrilabs.vuestra.acl.ext.control.Contexts.WITHOUT_PERSON;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

class AccessEvaluatorTest {
    private static Optional<Permission> effective(final Principal owner,
            final Visibility visibility, final Grant... grants) {
        return AccessEvaluator.effective(owner, visibility, List.of(grants), CONTEXT);
    }

    private static Grant grant(final Principal principal, final Permission permission) {
        return new Grant(principal, permission);
    }

    @Test
    void ownerPersonManages() {
        assertThat(effective(Principal.person(ME), Visibility.PRIVATE))
                .contains(Permission.MANAGE);
    }

    @Test
    void othersHaveNoAccessToPrivateEntities() {
        assertThat(effective(Principal.person(OTHER), Visibility.PRIVATE)).isEmpty();
        assertThat(effective(Principal.organization(FOREIGN_ORG), Visibility.PRIVATE)).isEmpty();
    }

    @Test
    void everybodyReadsEntitiesVisibleToAuthenticatedUsers() {
        assertThat(effective(Principal.person(OTHER), Visibility.AUTHENTICATED))
                .contains(Permission.READ);
        assertThat(AccessEvaluator.effective(Principal.person(OTHER), Visibility.AUTHENTICATED,
                List.of(), WITHOUT_PERSON)).contains(Permission.READ);
    }

    @Test
    void adminsOfTheOwnerOrganizationManage() {
        assertThat(effective(Principal.organization(ADMIN_ORG), Visibility.PRIVATE))
                .contains(Permission.MANAGE);
    }

    @Test
    void employeesOfTheOwnerOrganizationNeedAnEntry() {
        final Principal owner = Principal.organization(EMPLOYEE_ORG);

        assertThat(effective(owner, Visibility.PRIVATE)).isEmpty();
        assertThat(effective(owner, Visibility.PRIVATE, grant(owner, Permission.WRITE)))
                .contains(Permission.WRITE);
    }

    @ParameterizedTest
    @EnumSource(Permission.class)
    void entriesForThePersonApply(final Permission permission) {
        assertThat(effective(Principal.person(OTHER), Visibility.PRIVATE,
                grant(Principal.person(ME), permission))).contains(permission);
    }

    @ParameterizedTest
    @EnumSource(Permission.class)
    void entriesForAnOrganizationOfThePersonApply(final Permission permission) {
        assertThat(effective(Principal.person(OTHER), Visibility.PRIVATE,
                grant(Principal.organization(EMPLOYEE_ORG), permission))).contains(permission);
    }

    @Test
    void entriesForOthersDoNotApply() {
        assertThat(effective(Principal.person(OTHER), Visibility.PRIVATE,
                grant(Principal.person(OTHER), Permission.MANAGE),
                grant(Principal.organization(FOREIGN_ORG), Permission.MANAGE))).isEmpty();
    }

    @Test
    void theHighestPermissionWins() {
        assertThat(effective(Principal.person(OTHER), Visibility.AUTHENTICATED,
                grant(Principal.organization(EMPLOYEE_ORG), Permission.WRITE),
                grant(Principal.person(ME), Permission.READ))).contains(Permission.WRITE);
    }

    @Test
    void accessThroughArchivedOrganizationsIsLimitedToRead() {
        assertThat(effective(Principal.organization(ARCHIVED_ADMIN_ORG), Visibility.PRIVATE))
                .contains(Permission.READ);
        assertThat(effective(Principal.person(OTHER), Visibility.PRIVATE,
                grant(Principal.organization(ARCHIVED_EMPLOYEE_ORG), Permission.MANAGE)))
                .contains(Permission.READ);
    }

    @Test
    void entriesForThePersonAreNotLimitedByArchivedOrganizations() {
        assertThat(effective(Principal.organization(ARCHIVED_ADMIN_ORG), Visibility.PRIVATE,
                grant(Principal.person(ME), Permission.WRITE))).contains(Permission.WRITE);
    }

    @Test
    void loginsWithoutPersonOnlyReadEntitiesVisibleToAuthenticatedUsers() {
        final Principal owner = Principal.person(ME);
        final List<Grant> grants = List.of(grant(owner, Permission.MANAGE));

        assertThat(AccessEvaluator.effective(owner, Visibility.PRIVATE, grants, WITHOUT_PERSON))
                .isEmpty();
    }

    @Test
    void entitiesWithoutOwnerAreOnlyAccessibleThroughEntriesAndVisibility() {
        assertThat(effective(null, Visibility.PRIVATE)).isEmpty();
        assertThat(effective(null, Visibility.AUTHENTICATED)).contains(Permission.READ);
        assertThat(effective(null, Visibility.PRIVATE, grant(Principal.person(ME),
                Permission.WRITE))).contains(Permission.WRITE);
    }

    @Test
    void systemManagesEverything() {
        assertThat(AccessEvaluator.effective(Principal.person(UUID.randomUUID()),
                Visibility.PRIVATE, List.of(), AccessContext.system())).contains(Permission.MANAGE);
    }
}
