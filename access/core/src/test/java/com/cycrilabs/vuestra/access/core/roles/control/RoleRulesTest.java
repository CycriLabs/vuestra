package com.cycrilabs.vuestra.access.core.roles.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.access.api.roles.boundary.InvalidRoleRequestException;
import com.cycrilabs.vuestra.access.core.roles.entity.Role;

class RoleRulesTest {
    private static Role role(final String code, final boolean system,
            final boolean defaultForAll) {
        final Role role = new Role();
        role.setCode(code);
        role.setName(code);
        role.setSystem(system);
        role.setDefaultForAll(defaultForAll);
        return role;
    }

    @Test
    void derivesTheCodeFromTheName() throws InvalidRoleRequestException {
        assertThat(RoleRules.code("Project leads")).isEqualTo("project-leads");
        assertThat(RoleRules.code("  Über-Admins & Co. ")).isEqualTo("uber-admins-co");
    }

    @Test
    void rejectsNamesWithoutLettersOrDigits() {
        assertThatThrownBy(() -> RoleRules.code(" -- "))
                .isInstanceOf(InvalidRoleRequestException.class);
    }

    @Test
    void rejectsPermissionsOutsideTheCatalog() {
        assertThatThrownBy(() -> RoleRules.requireKnown(
                List.of("projects.create", "projects.fly", "issues.teleport"),
                Set.of("projects.create")))
                .isInstanceOf(InvalidRoleRequestException.class)
                .hasMessage("Unknown permissions: issues.teleport, projects.fly.");
        assertThatCode(() -> RoleRules.requireKnown(List.of("projects.create"),
                Set.of("projects.create", "issues.create"))).doesNotThrowAnyException();
    }

    @Test
    void keepsTheNameOfSystemRoles() {
        final Role member = role(Role.MEMBER, true, true);

        assertThatThrownBy(() -> RoleRules.requireRenamable(member, "Everybody"))
                .isInstanceOf(InvalidRoleRequestException.class);
        assertThatCode(() -> RoleRules.requireRenamable(member, " member "))
                .doesNotThrowAnyException();
        assertThatCode(() -> RoleRules.requireRenamable(role("reviewers", false, false),
                "Reviewers")).doesNotThrowAnyException();
    }

    @Test
    void keepsSystemRoles() {
        assertThatThrownBy(() -> RoleRules.requireDeletable(role(Role.ADMINISTRATOR, true, false)))
                .isInstanceOf(InvalidRoleRequestException.class);
        assertThatCode(() -> RoleRules.requireDeletable(role("reviewers", false, false)))
                .doesNotThrowAnyException();
    }

    @Test
    void doesNotAssignRolesForEverybody() {
        assertThatThrownBy(() -> RoleRules.requireAssignable(role(Role.MEMBER, true, true)))
                .isInstanceOf(InvalidRoleRequestException.class);
        assertThatCode(() -> RoleRules.requireAssignable(role(Role.ADMINISTRATOR, true, false)))
                .doesNotThrowAnyException();
    }

    @Test
    void keepsTheLastAdministrator() {
        final Role administrator = role(Role.ADMINISTRATOR, true, false);

        assertThatThrownBy(() -> RoleRules.requireUnassignable(administrator, 1))
                .isInstanceOf(InvalidRoleRequestException.class)
                .hasMessage("The last administrator cannot be removed.");
        assertThatCode(() -> RoleRules.requireUnassignable(administrator, 2))
                .doesNotThrowAnyException();
        assertThatCode(() -> RoleRules.requireUnassignable(role("reviewers", false, false), 1))
                .doesNotThrowAnyException();
    }
}
