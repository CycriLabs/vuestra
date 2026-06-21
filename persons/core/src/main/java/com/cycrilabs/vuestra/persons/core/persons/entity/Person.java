package com.cycrilabs.vuestra.persons.core.persons.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonType;

@Getter
@Setter
@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_email", columnNames = { Person.COLUMN_EMAIL })
})
@NamedQuery(name = Person.FIND_BY_EMAIL,
        query = "SELECT p FROM Person p WHERE p.email = :" + Person.COLUMN_EMAIL)
public class Person extends BaseEntity {
    public static final String FIND_BY_EMAIL = "Person.findByEmail";

    public static final String COLUMN_EMAIL = "email";

    @NotNull
    private PersonType personType;
    @NotBlank
    private String firstName;
    private String lastName;
    @NotBlank
    private String email;
    @OneToOne
    private Address address;
    @OneToOne
    private Settings settings;
}
