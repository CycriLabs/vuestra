package com.cycrilabs.vuestra.accounting.core.exchangerates.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.ExchangeRateSource;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Exchange rate of a currency pair, valid from its date on until the next rate of the pair:
 * {@code 1 fromCurrency = rate toCurrency}.
 */
@Getter
@Setter
@Entity
@Table(name = "exchange_rates", uniqueConstraints = @UniqueConstraint(
        name = "uk_exchange_rates_pair_date",
        columnNames = { "from_currency", "to_currency", "date" }))
@NamedQuery(name = ExchangeRate.FIND_ALL,
        query = "SELECT r FROM ExchangeRate r ORDER BY r.fromCurrency, r.toCurrency, r.date")
@NamedQuery(name = ExchangeRate.FIND_BY_PAIR_AND_DATE, query = """
        SELECT r FROM ExchangeRate r
        WHERE r.fromCurrency = :fromCurrency AND r.toCurrency = :toCurrency AND r.date = :date""")
public class ExchangeRate extends BaseEntity {
    /**
     * Number of decimal places a rate is stored with.
     */
    public static final int RATE_SCALE = 10;
    public static final String FIND_ALL = "ExchangeRate.findAll";
    public static final String FIND_BY_PAIR_AND_DATE = "ExchangeRate.findByPairAndDate";

    @NotNull
    @Column(length = 3)
    private String fromCurrency;
    @NotNull
    @Column(length = 3)
    private String toCurrency;
    @NotNull
    private LocalDate date;
    @NotNull
    @Column(precision = 19, scale = RATE_SCALE)
    private BigDecimal rate;
    @NotNull
    @Enumerated(EnumType.STRING)
    private ExchangeRateSource source;
}
