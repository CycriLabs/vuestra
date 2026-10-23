package com.cycrilabs.vuestra.persons.core.organizations.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationRole;
import com.cycrilabs.vuestra.persons.core.persons.entity.Person;

/**
 * Employment of a natural person by an organization, i.e. a juristic person. A person is employed
 * at most once per organization, but may be employed by several organizations. Start and end
 * date are optional and inclusive; an employment without end date has not ended.
 */
@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_employment_organization_person",
                columnNames = { Employment.COLUMN_ORGANIZATION_ID, Employment.COLUMN_PERSON_ID })
})
public class Employment extends BaseEntity {
    public static final String COLUMN_ORGANIZATION_ID = "organization_id";
    public static final String COLUMN_PERSON_ID = "person_id";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ORGANIZATION_ID,
            foreignKey = @ForeignKey(name = "fk_employment_organization"))
    private Person organization;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PERSON_ID, foreignKey = @ForeignKey(name = "fk_employment_person"))
    private Person person;
    @NotNull
    @Enumerated(EnumType.STRING)
    private OrganizationRole role = OrganizationRole.EMPLOYEE;
    private String jobTitle;
    private LocalDate startDate;
    private LocalDate endDate;

    /**
     * Whether the employment has started and not yet ended on the given date.
     */
    public boolean isActiveOn(@NotNull final LocalDate date) {
        return (startDate == null || !startDate.isAfter(date))
                && !hasEndedBefore(date);
    }

    /**
     * Whether the employment ended before the given date, i.e. the person is a former employee.
     */
    public boolean hasEndedBefore(@NotNull final LocalDate date) {
        return endDate != null && endDate.isBefore(date);
    }
}
