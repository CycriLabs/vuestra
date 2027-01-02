package com.cycrilabs.vuestra.persons.core.persons.entity;

import java.time.Instant;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

/**
 * A natural person, e.g. a user or an employee, or a juristic person, e.g. an organization. For
 * juristic persons, {@link #firstName} holds the name of the organization.
 * <p>
 * The email is optional. Among natural persons, it is unique regardless of case (index
 * {@code uk_person_email}) and identifies the person of a login. The email of a juristic person is
 * only a contact address: it may equal the email of other persons, and {@link #FIND_BY_EMAIL} does
 * not find it.
 */
@Getter
@Setter
@Entity
@NamedQuery(name = Person.FIND_BY_EMAIL,
        query = "SELECT p FROM Person p WHERE LOWER(p.email) = LOWER(:" + Person.COLUMN_EMAIL
                + ") AND p.personType = "
                + "com.cycrilabs.vuestra.persons.api.persons.entity.PersonType.NATURAL")
public class Person extends BaseEntity {
    public static final String FIND_BY_EMAIL = "Person.findByEmail";

    public static final String COLUMN_EMAIL = "email";

    @NotNull
    private PersonType personType;
    @NotNull
    @Enumerated(EnumType.STRING)
    private PersonStatus status = PersonStatus.ACTIVE;
    @NotBlank
    private String firstName;
    private String lastName;
    private String email;
    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    private Address address;
    @OneToOne
    private Settings settings;
    /**
     * Time the person was first resolved via a login; {@code null} if the person never logged in.
     */
    private Instant loginConnectedAt;
}
