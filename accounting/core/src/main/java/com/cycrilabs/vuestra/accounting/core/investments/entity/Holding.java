package com.cycrilabs.vuestra.accounting.core.investments.entity;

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

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Position of an investment account in a security at the end of a day. Holdings are derived from
 * the trades and prices and recalculated whenever they change; only open positions are stored.
 */
@Getter
@Setter
@Entity
@Table(name = "holdings", uniqueConstraints = @UniqueConstraint(
        name = "uk_holdings_account_security_date_currency",
        columnNames = { "account_id", "security_id", "date", "currency" }))
@NamedQuery(name = Holding.DELETE_BY_ACCOUNT,
        query = "DELETE FROM Holding h WHERE h.accountId = :accountId")
@NamedQuery(name = Holding.FIND_LATEST_BY_ACCOUNT, query = """
        SELECT h FROM Holding h
        WHERE h.accountId = :accountId AND h.date = (
            SELECT MAX(l.date) FROM Holding l
            WHERE l.accountId = h.accountId AND l.date <= :date)""")
public class Holding extends BaseEntity {
    public static final String DELETE_BY_ACCOUNT = "Holding.deleteByAccount";
    public static final String FIND_LATEST_BY_ACCOUNT = "Holding.findLatestByAccount";

    @NotNull
    @Column(name = "account_id")
    private UUID accountId;
    @NotNull
    @Column(name = "security_id")
    private UUID securityId;
    @NotNull
    private LocalDate date;
    @NotNull
    @Column(precision = 24, scale = 8)
    private BigDecimal qty;
    /**
     * Price per unit in the {@link #currency}.
     */
    @NotNull
    @Column(precision = 19, scale = 6)
    private BigDecimal price;
    /**
     * Market value ({@code qty * price}) in the {@link #currency}.
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal amount;
    /**
     * Currency of the security.
     */
    @NotNull
    @Column(length = 3)
    private String currency;
}
