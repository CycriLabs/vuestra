package com.cycrilabs.vuestra.accounting.core.marketdata.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.marketdata.entity.SecurityFundamentalsDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Latest key figures of a security read from a market-data provider; a security has at most one
 * snapshot, which is replaced by every newer one. The figures are those of
 * {@link SecurityFundamentalsDTO}.
 */
@Getter
@Setter
@Entity
@Table(name = "security_fundamentals", uniqueConstraints = @UniqueConstraint(
        name = "uk_security_fundamentals_security", columnNames = "security_id"))
@NamedQuery(name = SecurityFundamentals.FIND_BY_SECURITY,
        query = "SELECT f FROM SecurityFundamentals f WHERE f.security.id = :securityId")
@NamedQuery(name = SecurityFundamentals.FIND_BY_SECURITIES,
        query = "SELECT f FROM SecurityFundamentals f WHERE f.security.id IN :securityIds")
@NamedQuery(name = SecurityFundamentals.DELETE_BY_SECURITY,
        query = "DELETE FROM SecurityFundamentals f WHERE f.security = :security")
public class SecurityFundamentals extends BaseEntity {
    public static final String FIND_BY_SECURITY = "SecurityFundamentals.findBySecurity";
    public static final String FIND_BY_SECURITIES = "SecurityFundamentals.findBySecurities";
    public static final String DELETE_BY_SECURITY = "SecurityFundamentals.deleteBySecurity";

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_security_fundamentals_security"))
    private Security security;
    @NotNull
    private String provider;
    private String symbol;
    @Column(length = 3)
    private String currency;
    @Column(precision = 19, scale = 6)
    private BigDecimal price;
    @Column(precision = 24, scale = 4)
    private BigDecimal marketCap;
    @Column(precision = 19, scale = 6)
    private BigDecimal trailingPe;
    @Column(precision = 19, scale = 6)
    private BigDecimal forwardPe;
    @Column(precision = 19, scale = 6)
    private BigDecimal priceToSales;
    @Column(precision = 19, scale = 6)
    private BigDecimal priceToBook;
    @Column(precision = 19, scale = 6)
    private BigDecimal pegRatio;
    @Column(precision = 19, scale = 6)
    private BigDecimal enterpriseToEbitda;
    @Column(precision = 19, scale = 6)
    private BigDecimal dividendYield;
    @Column(precision = 19, scale = 6)
    private BigDecimal trailingEps;
    @Column(precision = 19, scale = 6)
    private BigDecimal beta;
    @Column(precision = 19, scale = 6)
    private BigDecimal fiftyTwoWeekHigh;
    @Column(precision = 19, scale = 6)
    private BigDecimal fiftyTwoWeekLow;
    @Column(precision = 19, scale = 6)
    private BigDecimal profitMargin;
    @Column(precision = 19, scale = 6)
    private BigDecimal returnOnEquity;
    private String sector;
    private String industry;
    /**
     * Time the figures were read from the provider.
     */
    @NotNull
    private Instant retrievedAt;
}
