package com.cycrilabs.vuestra.access.core.permissions.control;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.access.api.permissions.entity.PermissionDefinition;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;

class PermissionResolutionTest {
    private static final List<PermissionDefinition> CATALOG = List.of(
            new PermissionDefinition("projects.create", "projects", "Create projects"),
            new PermissionDefinition("access.roles.manage", "access", "Manage roles"));

    private static Role role(final String code, final boolean allPermissions,
            final String... permissions) {
        final Role role = new Role();
        role.setCode(code);
        role.setAllPermissions(allPermissions);
        role.setPermissions(Set.of(permissions));
        return role;
    }

    @Test
    void combinesThePermissionsOfAllRoles() {
        final Set<String> permissions = PermissionResolution.permissions(List.of(
                role(Role.MEMBER, false, "projects.create", "issues.create"),
                role("reviewer", false, "issues.create", "posts.create")), CATALOG);

        assertThat(permissions)
                .containsExactlyInAnyOrder("projects.create", "issues.create", "posts.create");
    }

    @Test
    void grantsTheWholeCatalogForARoleWithAllPermissions() {
        final Set<String> permissions = PermissionResolution.permissions(List.of(
                role(Role.MEMBER, false, "issues.create"),
                role(Role.ADMINISTRATOR, true)), CATALOG);

        assertThat(permissions).containsExactlyInAnyOrder("issues.create", "projects.create",
                "access.roles.manage");
    }

    @Test
    void hasNoPermissionsWithoutRoles() {
        assertThat(PermissionResolution.permissions(List.of(), CATALOG)).isEmpty();
    }

    @Test
    void recognizesInitialAdministratorsIgnoringCaseAndWhitespace() {
        final List<String> administrators = List.of(" Alice@Maildrop.cc ");

        assertThat(PermissionResolution.isInitialAdministrator("alice@maildrop.cc",
                administrators)).isTrue();
        assertThat(PermissionResolution.isInitialAdministrator("bob@maildrop.cc",
                administrators)).isFalse();
        assertThat(PermissionResolution.isInitialAdministrator(null, administrators)).isFalse();
        assertThat(PermissionResolution.isInitialAdministrator(" ", administrators)).isFalse();
    }

    @Test
    void findsHeldRolesByCode() {
        final List<Role> roles = List.of(role(Role.MEMBER, false));

        assertThat(PermissionResolution.holds(roles, Role.MEMBER)).isTrue();
        assertThat(PermissionResolution.holds(roles, Role.ADMINISTRATOR)).isFalse();
    }
}
