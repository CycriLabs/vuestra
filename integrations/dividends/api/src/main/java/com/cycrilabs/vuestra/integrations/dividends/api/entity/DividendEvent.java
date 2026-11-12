package com.cycrilabs.vuestra.integrations.dividends.api.entity;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dividend of a security, past or announced, as read from a dividend data provider. The security
 * is known to the caller; an event is identified by its security and its ex date.
 */
@Getter
@Setter
@NoArgsConstructor
public class DividendEvent {
    /**
     * First day the security trades without the dividend; holders at the end of the day before
     * receive it.
     */
    private LocalDate exDate;
    /**
     * Day the dividend was declared; {@code null} if unknown.
     */
    private LocalDate declarationDate;
    /**
     * Day the holders entitled to the dividend are determined; {@code null} if unknown.
     */
    private LocalDate recordDate;
    /**
     * Day the dividend is paid; {@code null} if unknown.
     */
    private LocalDate paymentDate;
    /**
     * Gross dividend per share in the {@link #currency}.
     */
    private BigDecimal amountPerShare;
    /**
     * ISO 4217 code of the currency of the {@link #amountPerShare}; {@code null} if the provider
     * does not tell it, the currency of the security is assumed then.
     */
    private String currency;
    private DividendStatus status;

    /**
     * The day the dividend is expected in the account: the payment date or, if it is unknown,
     * the ex date.
     */
    public LocalDate expectedPaymentDate() {
        return paymentDate == null ? exDate : paymentDate;
    }
}
