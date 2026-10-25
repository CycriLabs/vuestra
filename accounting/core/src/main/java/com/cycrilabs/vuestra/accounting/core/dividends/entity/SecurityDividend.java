package com.cycrilabs.vuestra.accounting.core.dividends.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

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
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendEventDTO;
import com.cycrilabs.vuestra.accounting.api.dividends.entity.DividendStatus;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Dividend of a security, past or announced, read from a dividend data provider; the fields are
 * those of {@link DividendEventDTO}. An event is identified by its security and ex date and is
 * updated by later reads, but never deleted by them, so the data survives failures and gaps of
 * the provider.
 */
@Getter
@Setter
@Entity
@Table(name = "security_dividends", uniqueConstraints = @UniqueConstraint(
        name = "uk_security_dividends_security_ex_date",
        columnNames = { "security_id", "ex_date" }))
@NamedQuery(name = SecurityDividend.FIND_BY_SECURITY_AND_EX_DATE, query = """
        SELECT d FROM SecurityDividend d
        WHERE d.security.id = :securityId AND d.exDate = :exDate""")
@NamedQuery(name = SecurityDividend.FIND_BY_SECURITIES, query = """
        SELECT d FROM SecurityDividend d JOIN FETCH d.security
        WHERE d.security.id IN :securityIds
        ORDER BY d.exDate""")
@NamedQuery(name = SecurityDividend.FIND_IN_PAYMENT_PERIOD, query = """
        SELECT d FROM SecurityDividend d JOIN FETCH d.security
        WHERE COALESCE(d.paymentDate, d.exDate) >= :start
            AND COALESCE(d.paymentDate, d.exDate) <= :end
        ORDER BY COALESCE(d.paymentDate, d.exDate), d.security.ticker""")
@NamedQuery(name = SecurityDividend.FIND_OLDEST_EX_DATE, query = """
        SELECT MIN(d.exDate) FROM SecurityDividend d WHERE d.security.id = :securityId""")
@NamedQuery(name = SecurityDividend.DELETE_BY_SECURITY,
        query = "DELETE FROM SecurityDividend d WHERE d.security = :security")
public class SecurityDividend extends BaseEntity {
    public static final String FIND_BY_SECURITY_AND_EX_DATE =
            "SecurityDividend.findBySecurityAndExDate";
    public static final String FIND_BY_SECURITIES = "SecurityDividend.findBySecurities";
    public static final String FIND_IN_PAYMENT_PERIOD = "SecurityDividend.findInPaymentPeriod";
    public static final String FIND_OLDEST_EX_DATE = "SecurityDividend.findOldestExDate";
    public static final String DELETE_BY_SECURITY = "SecurityDividend.deleteBySecurity";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_security_dividends_security"))
    private Security security;
    @NotNull
    private LocalDate exDate;
    private LocalDate declarationDate;
    private LocalDate recordDate;
    private LocalDate paymentDate;
    /**
     * Gross dividend per share in the {@link #currency}.
     */
    @NotNull
    @Column(precision = 19, scale = 6)
    private BigDecimal amountPerShare;
    /**
     * Currency of the {@link #amountPerShare}; the currency of the security if the provider did
     * not tell it.
     */
    @NotNull
    @Column(length = 3)
    private String currency;
    @NotNull
    @Enumerated(EnumType.STRING)
    private DividendStatus status;
    /**
     * Id of the provider the event was last read from.
     */
    @NotNull
    private String provider;
    /**
     * Time the event was last read from the provider.
     */
    @NotNull
    private Instant retrievedAt;

    /**
     * The payment date or, if it is unknown, the ex date.
     */
    public LocalDate expectedPaymentDate() {
        return paymentDate == null ? exDate : paymentDate;
    }
}
