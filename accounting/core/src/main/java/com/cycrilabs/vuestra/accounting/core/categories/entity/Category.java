package com.cycrilabs.vuestra.accounting.core.categories.entity;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryClassification;
import com.cycrilabs.vuestra.accounting.api.categories.entity.Icon;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Category of transactions. Categories form a hierarchy of at most two levels: root categories
 * (e.g. "Food") and their subcategories (e.g. "Groceries"). Budgets are allocated per root
 * category; subcategories roll up into their root.
 */
@Getter
@Setter
@Entity
@Table(name = "categories")
@NamedQuery(name = Category.FIND_ALL, query = "SELECT c FROM Category c")
@NamedQuery(name = Category.COUNT_ALL, query = "SELECT COUNT(c) FROM Category c")
@NamedQuery(name = Category.FIND_CHILDREN,
        query = "SELECT c FROM Category c WHERE c.parentId = :parentId")
public class Category extends BaseEntity {
    public static final String FIND_ALL = "Category.findAll";
    public static final String COUNT_ALL = "Category.countAll";
    public static final String FIND_CHILDREN = "Category.findChildren";

    public static final String COLUMN_PARENT_ID = "parent_id";

    @NotNull
    private String name;
    @NotNull
    private String color;
    @NotNull
    @Enumerated(EnumType.STRING)
    private Icon icon;
    @NotNull
    @Enumerated(EnumType.STRING)
    private CategoryClassification classification;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_PARENT_ID, foreignKey = @ForeignKey(name = "fk_parent_category"))
    private Category parent;
    @Column(name = COLUMN_PARENT_ID, insertable = false, updatable = false)
    private UUID parentId;

    public boolean isRoot() {
        return parent == null;
    }
}
