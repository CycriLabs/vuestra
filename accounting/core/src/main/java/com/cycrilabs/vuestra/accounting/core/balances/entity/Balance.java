package com.cycrilabs.vuestra.accounting.core.balances.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.core.balances.control.BalanceCalculator;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Balance of an account at the end of a day, calculated by the {@link BalanceCalculator} from
 * the entries of the account. Balances are derived data: they are deleted and recalculated
 * whenever an entry of the account changes.
 */
@Getter
@Setter
@Entity
@Table(name = "balances", uniqueConstraints = @UniqueConstraint(
        name = "uk_balances_account_date", columnNames = { "account_id", "date" }))
@NamedQuery(name = Balance.FIND_BY_ACCOUNT_AND_PERIOD, query = """
        SELECT b FROM Balance b
        WHERE b.accountId = :accountId AND b.date >= :from AND b.date <= :to
        ORDER BY b.date""")
@NamedQuery(name = Balance.FIND_LATEST_ON_OR_BEFORE, query = """
        SELECT b FROM Balance b
        WHERE b.accountId = :accountId AND b.date <= :date
        ORDER BY b.date DESC""")
@NamedQuery(name = Balance.FIND_LATEST_OF_ACCOUNTS, query = """
        SELECT b FROM Balance b
        WHERE b.accountId IN :accountIds AND b.date = (
            SELECT MAX(p.date) FROM Balance p
            WHERE p.accountId = b.accountId AND p.date <= :date)""")
@NamedQuery(name = Balance.DELETE_FROM, query = """
        DELETE FROM Balance b WHERE b.accountId = :accountId AND b.date >= :from""")
@NamedQuery(name = Balance.FIND_ACCOUNTS_WITHOUT_BALANCES, query = """
        SELECT DISTINCT e.accountId FROM Entry e
        WHERE NOT EXISTS (SELECT 1 FROM Balance b WHERE b.accountId = e.accountId)""")
@NamedQuery(name = Balance.FIND_ALL_IN_PERIOD, query = """
        SELECT b FROM Balance b
        WHERE b.accountId IN :accountIds AND b.date <= :end AND (b.date >= :start OR b.date = (
            SELECT MAX(p.date) FROM Balance p
            WHERE p.accountId = b.accountId AND p.date < :start))""")
public class Balance extends BaseEntity {
    public static final String FIND_ALL_IN_PERIOD = "Balance.findAllInPeriod";
    public static final String FIND_BY_ACCOUNT_AND_PERIOD = "Balance.findByAccountAndPeriod";
    public static final String FIND_LATEST_ON_OR_BEFORE = "Balance.findLatestOnOrBefore";
    public static final String FIND_LATEST_OF_ACCOUNTS = "Balance.findLatestOfAccounts";
    public static final String DELETE_FROM = "Balance.deleteFrom";
    public static final String FIND_ACCOUNTS_WITHOUT_BALANCES =
            "Balance.findAccountsWithoutBalances";

    @NotNull
    @Column(name = "account_id")
    private UUID accountId;
    @NotNull
    private LocalDate date;
    @NotNull
    @Column(length = 3)
    private String currency;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal startCashBalance;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal startNonCashBalance;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal cashInflows;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal cashOutflows;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal nonCashInflows;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal nonCashOutflows;
    /**
     * Change of the market value of holdings; filled once investments are supported.
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal netMarketFlows;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal cashAdjustments;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal nonCashAdjustments;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal cashBalance;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal nonCashBalance;
    /**
     * Total balance at the end of the day ({@code cashBalance + nonCashBalance}).
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal balance;
}
