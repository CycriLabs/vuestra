package com.cycrilabs.vuestra.acl.ext.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.service.api.exception.AccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class AccessGuardTest {
    @Test
    void withoutReadTheEntityIsNotFound() {
        assertThatThrownBy(() -> AccessGuard.require(Optional.empty(), Permission.READ,
                "Project", "p1"))
                .isInstanceOf(DataNotFoundException.class)
                .hasMessage("Project \"p1\" not found.");
    }

    @Test
    void aTooLowPermissionIsDenied() {
        assertThatThrownBy(() -> AccessGuard.require(Optional.of(Permission.READ),
                Permission.WRITE, "Project", "p1"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Project \"p1\" requires the permission WRITE; you have READ.");
    }

    @Test
    void aSufficientPermissionIsReturned() throws DataNotFoundException {
        assertThat(AccessGuard.require(Optional.of(Permission.MANAGE), Permission.WRITE,
                "Project", "p1")).isEqualTo(Permission.MANAGE);
    }
}
