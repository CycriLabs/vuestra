package com.cycrilabs.vuestra.accounting.core.investments.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

import com.cycrilabs.vuestra.accounting.api.investments.entity.TradeType;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;

/**
 * Entry that buys or sells a security or receives a dividend in an investment account. The
 * {@link Entry#getAmount() amount} is the cash effect in the currency of the account:
 * {@code -(value + fee)} for buys, {@code -value - fee} with a negative value for sells and
 * {@code value - fee} for dividends.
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
@NamedQuery(name = Trade.FIND_BY_TYPE_AND_STATUS_IN_PERIOD, query = """
        SELECT t FROM Trade t JOIN FETCH t.security
        WHERE t.accountId IN :accountIds AND t.type = :type AND t.status = :status
            AND t.date >= :start AND t.date <= :end""")
@NamedQuery(name = Trade.FIND_FINAL_POSITION_TRADES, query = """
        SELECT t FROM Trade t JOIN FETCH t.security
        WHERE t.accountId IN :accountIds AND t.status = :status AND t.type <> :dividend
        ORDER BY t.date""")
@NamedQuery(name = Trade.FIND_EARLIEST_FINAL_DATE, query = """
        SELECT MIN(t.date) FROM Trade t
        WHERE t.accountId IN :accountIds AND t.status = :status""")
@NamedQuery(name = Trade.FIND_HELD_SECURITY_IDS, query = """
        SELECT t.security.id FROM Trade t
        WHERE t.accountId IN :accountIds AND t.status = :status
            AND t.type <> :dividend AND t.date <= :date
        GROUP BY t.security.id
        HAVING SUM(t.qty) > 0""")
@Audited
public class Trade extends Entry {
    public static final String FIND_FINAL_BY_ACCOUNT = "Trade.findFinalByAccount";
    public static final String FIND_ACCOUNTS_BY_SECURITY = "Trade.findAccountsBySecurity";
    public static final String FIND_BY_TYPE_AND_STATUS_IN_PERIOD =
            "Trade.findByTypeAndStatusInPeriod";
    public static final String FIND_HELD_SECURITY_IDS = "Trade.findHeldSecurityIds";
    public static final String FIND_EARLIEST_FINAL_DATE = "Trade.findEarliestFinalDate";
    public static final String FIND_FINAL_POSITION_TRADES = "Trade.findFinalPositionTrades";

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(updatable = false)
    private TradeType type;

    @NotNull
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id", foreignKey = @ForeignKey(name = "fk_trades_security"))
    private Security security;
    /**
     * Quantity bought (positive) or sold (negative); for dividends the quantity they are paid
     * for (positive).
     */
    @NotNull
    @Column(precision = 24, scale = 8)
    private BigDecimal qty;
    /**
     * Price per unit in the currency of the security; for dividends the dividend per unit.
     */
    @NotNull
    @Column(precision = 19, scale = 6)
    private BigDecimal price;
    /**
     * {@code qty * price} in the currency of the account, converted at the trade date; for
     * dividends the gross dividend.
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

    public boolean isDividend() {
        return type == TradeType.DIVIDEND;
    }

    /**
     * Change of the quantity held: the traded quantity for buys and sells, zero for dividends.
     */
    public BigDecimal positionChange() {
        return isDividend() ? BigDecimal.ZERO : qty;
    }
}
