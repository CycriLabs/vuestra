package com.cycrilabs.vuestra.accounting.core.budgets.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Amount of a budget allocated to a root expense category.
 */
@Getter
@Setter
@Entity
@Table(name = "budget_categories", uniqueConstraints = @UniqueConstraint(
        name = "uk_budget_categories_budget_category",
        columnNames = { "budget_id", "category_id" }))
@NamedQuery(name = BudgetCategory.DELETE_BY_CATEGORY,
        query = "DELETE FROM BudgetCategory b WHERE b.category = :category")
@NamedQuery(name = BudgetCategory.DELETE_ALL, query = "DELETE FROM BudgetCategory b")
public class BudgetCategory extends BaseEntity {
    public static final String DELETE_BY_CATEGORY = "BudgetCategory.deleteByCategory";
    public static final String DELETE_ALL = "BudgetCategory.deleteAll";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", foreignKey = @ForeignKey(name = "fk_budget_categories_budget"))
    private Budget budget;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id",
            foreignKey = @ForeignKey(name = "fk_budget_categories_category"))
    private Category category;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal budgetedSpending = BigDecimal.ZERO;
}
