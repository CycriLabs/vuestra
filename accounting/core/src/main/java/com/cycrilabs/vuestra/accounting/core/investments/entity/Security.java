package com.cycrilabs.vuestra.accounting.core.investments.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetClass;
import com.cycrilabs.vuestra.accounting.api.shared.entity.AssetSubClass;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Tradable instrument, e.g. a stock, an ETF or a crypto currency. A security is identified by
 * its ticker and the operating MIC of its exchange, because the same ticker can denote different
 * instruments on different exchanges.
 */
@Getter
@Setter
@Entity
@Table(name = "securities")
@NamedQuery(name = Security.FIND_ALL, query = "SELECT s FROM Security s ORDER BY s.ticker")
@NamedQuery(name = Security.FIND_BY_IDENTITY, query = """
        SELECT s FROM Security s
        WHERE UPPER(s.ticker) = UPPER(:ticker)
            AND COALESCE(s.exchangeOperatingMic, '') = COALESCE(:exchangeOperatingMic, '')""")
@NamedQuery(name = Security.FIND_BY_ISIN, query = "SELECT s FROM Security s WHERE s.isin = :isin")
public class Security extends BaseEntity {
    public static final String FIND_ALL = "Security.findAll";
    public static final String FIND_BY_IDENTITY = "Security.findByIdentity";
    public static final String FIND_BY_ISIN = "Security.findByIsin";

    @NotNull
    private String ticker;
    @NotNull
    private String name;
    /**
     * ISO 10383 operating MIC of the exchange, e.g. {@code XNAS}; {@code null} for instruments
     * that are not traded on an exchange (e.g. crypto currencies).
     */
    @Column(length = 4)
    private String exchangeOperatingMic;
    @Column(length = 2)
    private String countryCode;
    /**
     * Currency of the prices of the security.
     */
    @NotNull
    @Column(length = 3)
    private String currency;
    /**
     * ISO 6166 International Securities Identification Number; unique if given.
     */
    @Column(length = 12)
    private String isin;
    @Enumerated(EnumType.STRING)
    private AssetClass assetClass;
    @Enumerated(EnumType.STRING)
    private AssetSubClass assetSubClass;
    /**
     * Time the price synchronization last tried to read the price; {@code null} if never.
     */
    private Instant priceSyncLastAttemptAt;
    /**
     * Time the price synchronization last read and applied the price; {@code null} if never.
     */
    private Instant priceSyncLastSuccessAt;
    /**
     * Reason the last attempt of the price synchronization failed; {@code null} if it succeeded.
     */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String priceSyncLastError;
}
