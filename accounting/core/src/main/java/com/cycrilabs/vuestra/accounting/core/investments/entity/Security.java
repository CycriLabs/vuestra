package com.cycrilabs.vuestra.accounting.core.investments.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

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
public class Security extends BaseEntity {
    public static final String FIND_ALL = "Security.findAll";
    public static final String FIND_BY_IDENTITY = "Security.findByIdentity";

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
}
