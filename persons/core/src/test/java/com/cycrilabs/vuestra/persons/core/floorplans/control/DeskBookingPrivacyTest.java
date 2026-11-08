package com.cycrilabs.vuestra.persons.core.floorplans.control;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.core.floorplans.entity.DeskBookingSettings;

class DeskBookingPrivacyTest {
    @Test
    void employeesSeeNamesUnlessTheOrganizationHidesThem() {
        final DeskBookingSettings settings = new DeskBookingSettings();
        assertThat(DeskBookingPrivacy.showsBookerNames(settings, false)).isTrue();

        settings.setBookerNamesVisible(false);
        assertThat(DeskBookingPrivacy.showsBookerNames(settings, false)).isFalse();
    }

    @Test
    void adminsAlwaysSeeNames() {
        final DeskBookingSettings settings = new DeskBookingSettings();
        settings.setBookerNamesVisible(false);

        assertThat(DeskBookingPrivacy.showsBookerNames(settings, true)).isTrue();
    }

    @Test
    void ownBookingsAlwaysShowTheirPerson() {
        assertThat(DeskBookingPrivacy.showsBooker(false, true)).isTrue();
        assertThat(DeskBookingPrivacy.showsBooker(false, false)).isFalse();
        assertThat(DeskBookingPrivacy.showsBooker(true, false)).isTrue();
    }
}
