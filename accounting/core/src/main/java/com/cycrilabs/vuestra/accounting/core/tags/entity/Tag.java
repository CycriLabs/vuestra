package com.cycrilabs.vuestra.accounting.core.tags.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = Tag.TABLE_NAME)
@NamedQuery(name = Tag.FIND_ALL, query = "SELECT t FROM Tag t")
@NamedQuery(name = Tag.COUNT_ALL, query = "SELECT COUNT(t) FROM Tag t")
public class Tag extends BaseEntity {
    public static final String TABLE_NAME = "tags";
    public static final String FIND_ALL = "Tag.findAll";
    public static final String COUNT_ALL = "Tag.countAll";

    @NotNull
    private String name;
    @NotNull
    private String color;
}
