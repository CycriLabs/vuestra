package com.cycrilabs.vuestra.persons.core.organizations.control;

import java.text.MessageFormat;
import java.time.LocalDate;

import jakarta.validation.constraints.NotNull;

import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;
import com.cycrilabs.vuestra.persons.core.organizations.entity.Employment;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Domain rules of employments: organizations are juristic persons, employees are natural persons,
 * and an employment does not end before it starts.
 */
public final class EmploymentValidator {
    private EmploymentValidator() {
    }

    public static void validate(@NotNull final Employment employment) {
        validateOrganization(employment.getOrganization());
        validateEmployee(employment.getPerson());
        validateDates(employment.getStartDate(), employment.getEndDate());
    }

    public static void validateOrganization(@NotNull final Person organization) {
        if (organization.getPersonType() != PersonType.JURISTIC) {
            throw new InvalidEmploymentException(MessageFormat.format(
                    "Person \"{0}\" is not an organization.", organization.getId()));
        }
    }

    public static void validateEmployee(@NotNull final Person employee) {
        if (employee.getPersonType() != PersonType.NATURAL) {
            throw new InvalidEmploymentException(MessageFormat.format(
                    "Person \"{0}\" is not a natural person and cannot be employed.",
                    employee.getId()));
        }
    }

    public static void validateDates(final LocalDate startDate, final LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new InvalidEmploymentException(MessageFormat.format(
                    "End date {0} is before start date {1}.", endDate, startDate));
        }
    }
}
