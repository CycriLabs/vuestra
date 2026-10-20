package com.cycrilabs.vuestra.accounting.core.investments.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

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

import com.cycrilabs.vuestra.accounting.api.investments.entity.SecurityPriceDTO;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Closing price of a security on a day, valid until the next price.
 */
@Getter
@Setter
@Entity
@Table(name = "security_prices", uniqueConstraints = @UniqueConstraint(
        name = "uk_security_prices_security_date_currency",
        columnNames = { "security_id", "date", "currency" }))
@NamedQuery(name = SecurityPrice.FIND_BY_SECURITIES, query = """
        SELECT p FROM SecurityPrice p WHERE p.security.id IN :securityIds ORDER BY p.date""")
@NamedQuery(name = SecurityPrice.FIND_LATEST_BY_SECURITIES, query = """
        SELECT p FROM SecurityPrice p
        WHERE p.security.id IN :securityIds
            AND p.date = (SELECT MAX(o.date) FROM SecurityPrice o WHERE o.security = p.security)""")
@NamedQuery(name = SecurityPrice.FIND_BY_SECURITY_AND_DATE, query = """
        SELECT p FROM SecurityPrice p WHERE p.security = :security AND p.date = :date""")
@NamedQuery(name = SecurityPrice.DELETE_BY_SECURITY,
        query = "DELETE FROM SecurityPrice p WHERE p.security = :security")
public class SecurityPrice extends BaseEntity {
    public static final String FIND_BY_SECURITIES = "SecurityPrice.findBySecurities";
    public static final String FIND_LATEST_BY_SECURITIES = "SecurityPrice.findLatestBySecurities";
    public static final String FIND_BY_SECURITY_AND_DATE = "SecurityPrice.findBySecurityAndDate";
    public static final String DELETE_BY_SECURITY = "SecurityPrice.deleteBySecurity";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_security_prices_security"))
    private Security security;
    @NotNull
    private LocalDate date;
    @NotNull
    @Column(precision = 19, scale = 6)
    private BigDecimal price;
    @NotNull
    @Column(length = 3)
    private String currency;
    /**
     * Time the provider quoted the price at; {@code null} for a manual price.
     */
    private Instant priceTime;
    /**
     * {@link SecurityPriceDTO#MANUAL_SOURCE} or the id of the market-data provider.
     */
    @NotNull
    private String source;
}
