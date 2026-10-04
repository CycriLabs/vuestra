package com.cycrilabs.vuestra.accounting.core.budgets.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Planned spending and income of a month. Actual amounts are never stored; they are calculated
 * from the ledger.
 */
@Getter
@Setter
@Entity
@Table(name = "budgets", uniqueConstraints = @UniqueConstraint(
        name = "uk_budgets_period", columnNames = { "start_date", "end_date" }))
@NamedQuery(name = Budget.FIND_BY_PERIOD, query = """
        SELECT b FROM Budget b WHERE b.startDate = :startDate AND b.endDate = :endDate""")
public class Budget extends BaseEntity {
    public static final String FIND_BY_PERIOD = "Budget.findByPeriod";

    @NotNull
    private LocalDate startDate;
    @NotNull
    private LocalDate endDate;
    @NotNull
    @Column(length = 3)
    private String currency;
    /**
     * Planned total spending; {@code null} if not planned.
     */
    @Column(precision = 19, scale = 4)
    private BigDecimal budgetedSpending;
    /**
     * Expected income; {@code null} if not planned.
     */
    @Column(precision = 19, scale = 4)
    private BigDecimal expectedIncome;
    @OneToMany(mappedBy = "budget", fetch = FetchType.LAZY, cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<BudgetCategory> categories = new ArrayList<>();
}
