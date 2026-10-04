package com.cycrilabs.vuestra.accounting.core.investments.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;

/**
 * Entry that buys or sells a security in an investment account. The {@link Entry#getAmount()
 * amount} is the cash effect in the currency of the account:
 * {@code -(value + fee)} for buys and {@code -value - fee} with a negative value for sells.
 */
@Getter
@Setter
@Entity
@Table(name = "trades")
@PrimaryKeyJoinColumn(foreignKey = @ForeignKey(name = "fk_trades_entry"))
@NamedQuery(name = Trade.FIND_FINAL_BY_ACCOUNT, query = """
        SELECT t FROM Trade t JOIN FETCH t.security
        WHERE t.accountId = :accountId AND t.status = :status
        ORDER BY t.date, t.created""")
@NamedQuery(name = Trade.FIND_ACCOUNTS_BY_SECURITY, query = """
        SELECT DISTINCT t.accountId FROM Trade t WHERE t.security = :security""")
@Audited
public class Trade extends Entry {
    public static final String FIND_FINAL_BY_ACCOUNT = "Trade.findFinalByAccount";
    public static final String FIND_ACCOUNTS_BY_SECURITY = "Trade.findAccountsBySecurity";

    @NotNull
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id", foreignKey = @ForeignKey(name = "fk_trades_security"))
    private Security security;
    /**
     * Quantity bought (positive) or sold (negative).
     */
    @NotNull
    @Column(precision = 24, scale = 8)
    private BigDecimal qty;
    /**
     * Price per unit in the currency of the security.
     */
    @NotNull
    @Column(precision = 19, scale = 6)
    private BigDecimal price;
    /**
     * {@code qty * price} in the currency of the account, converted at the trade date.
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal value;
    /**
     * Fees in the currency of the account.
     */
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal fee = BigDecimal.ZERO;
}
