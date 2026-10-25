package com.cycrilabs.vuestra.accounting.api.reports.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dividend payment of a security, received or expected.
 */
@Getter
@Setter
@NoArgsConstructor
public class DividendPaymentDTO {
    /**
     * Month of the {@link #paymentDate} as ISO 8601 year and month, e.g. {@code 2026-09}.
     */
    private String month;
    private DividendPaymentType type;
    private UUID securityId;
    private String ticker;
    private String name;
    /**
     * Ex date of the dividend; {@code null} for received payments.
     */
    private LocalDate exDate;
    /**
     * Booking date of a received payment, (expected) payment date of the others; the ex date if
     * the payment date is unknown.
     */
    private LocalDate paymentDate;
    /**
     * Number of shares the dividend is paid for.
     */
    private BigDecimal quantity;
    /**
     * Gross dividend per share in the {@link #securityCurrency}.
     */
    private BigDecimal amountPerShare;
    /**
     * Currency of the {@link #amountPerShare}.
     */
    private String securityCurrency;
    /**
     * Amount after taxes and fees in the currency of the report.
     */
    private BigDecimal net;
    /**
     * Amount before taxes and fees in the currency of the report.
     */
    private BigDecimal gross;
    /**
     * Whether the {@link #net} amount of an expected payment equals its gross amount, because no
     * dividend of the security was booked in the last twelve months to derive the taxes from.
     */
    private boolean netEstimated;
}
