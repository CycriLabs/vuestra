package com.cycrilabs.vuestra.persons.core.organizations.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;

class EmploymentTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    private static Employment employment(final LocalDate startDate, final LocalDate endDate) {
        final Employment employment = new Employment();
        employment.setStartDate(startDate);
        employment.setEndDate(endDate);
        return employment;
    }

    @Test
    void isAnEmployeeByDefault() {
        assertThat(new Employment().getRole()).isEqualTo(OrganizationRole.EMPLOYEE);
    }

    @Test
    void isActiveWithoutDates() {
        final Employment employment = employment(null, null);

        assertThat(employment.isActiveOn(TODAY)).isTrue();
        assertThat(employment.hasEndedBefore(TODAY)).isFalse();
    }

    @Test
    void isActiveOnItsStartAndEndDate() {
        final Employment employment = employment(TODAY, TODAY);

        assertThat(employment.isActiveOn(TODAY)).isTrue();
        assertThat(employment.hasEndedBefore(TODAY)).isFalse();
    }

    @Test
    void isNotActiveBeforeItStarts() {
        final Employment employment = employment(TODAY.plusDays(1), null);

        assertThat(employment.isActiveOn(TODAY)).isFalse();
        assertThat(employment.hasEndedBefore(TODAY)).isFalse();
    }

    @Test
    void isFormerAfterItEnded() {
        final Employment employment = employment(null, TODAY.minusDays(1));

        assertThat(employment.isActiveOn(TODAY)).isFalse();
        assertThat(employment.hasEndedBefore(TODAY)).isTrue();
    }
}
