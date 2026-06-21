package com.cycrilabs.vuestra.persons.core.persons.entity;

import jakarta.persistence.Entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
public class Settings extends BaseEntity {
    private String theme;
}
