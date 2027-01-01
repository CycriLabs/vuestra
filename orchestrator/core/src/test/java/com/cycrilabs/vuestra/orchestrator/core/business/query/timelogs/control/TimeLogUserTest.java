package com.cycrilabs.vuestra.orchestrator.core.business.query.timelogs.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

class TimeLogUserTest {
    @Test
    void usesThePerson() {
        assertThat(TimeLogUser.getId(user("person-id", "user-name"))).isEqualTo("person-id");
    }

    @Test
    void usesTheUserNameWithoutPerson() {
        assertThat(TimeLogUser.getId(user(null, "user-name"))).isEqualTo("user-name");
    }

    @Test
    void hasNoIdWithoutPersonAndUserName() {
        assertThat(TimeLogUser.getId(user(null, null))).isNull();
    }

    private static AuthenticatedUser user(final String personId, final String userName) {
        final AuthenticatedUser user = new AuthenticatedUser();
        user.setPersonId(personId);
        user.setPreferredUsername(userName);
        return user;
    }
}
