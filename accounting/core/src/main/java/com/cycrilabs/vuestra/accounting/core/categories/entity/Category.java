package com.cycrilabs.vuestra.accounting.core.categories.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.entity.Icon;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "categories")
@NamedQuery(name = Category.FIND_ALL, query = "SELECT c FROM Category c")
@NamedQuery(name = Category.COUNT_ALL, query = "SELECT COUNT(c) FROM Category c")
public class Category extends BaseEntity {
    public static final String FIND_ALL = "Category.findAll";
    public static final String COUNT_ALL = "Category.countAll";

    @NotNull
    private String name;
    @NotNull
    private String color;
    @NotNull
    @Enumerated(EnumType.STRING)
    private Icon icon;
    @OneToOne
    @JoinColumn(name = "parent_id", foreignKey = @ForeignKey(name = "fk_parent_category"))
    private Category parent;
}
