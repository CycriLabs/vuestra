package com.cycrilabs.vuestra.accounting.core.institutions.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.institutions.entity.InstitutionType;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "institutions")
@NamedQuery(name = Institution.FIND_ALL, query = "SELECT i FROM Institution i")
@NamedQuery(name = Institution.COUNT_ALL, query = "SELECT COUNT(i) FROM Institution i")
public class Institution extends BaseEntity {
    public static final String FIND_ALL = "Institution.findAll";
    public static final String COUNT_ALL = "Institution.countAll";

    @NotNull
    private String name;
    @NotNull
    @Enumerated(EnumType.STRING)
    private InstitutionType type;
    @NotNull
    private String color;
    private String iconUrl;
}
