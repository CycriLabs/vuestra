package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Earnings announcement of the earnings calendar: a stored {@link EarningsEventDTO} with its
 * security.
 */
@Getter
@Setter
@NoArgsConstructor
public class EarningsCalendarEventDTO extends EarningsSecurityDTO {
    private UUID id;
    /**
     * The fiscal quarter as label, e.g. {@code Q3 2026}; {@code null} if fiscal year or quarter
     * is unknown, the {@link #fiscalPeriodEnd} identifies the quarter then.
     */
    private String fiscalPeriod;
    private Integer fiscalYear;
    private Integer fiscalQuarter;
    private LocalDate fiscalPeriodEnd;
    private LocalDate announcementDate;
    private EarningsAnnouncementTiming announcementTiming;
    /**
     * {@code REPORTED} if the reported EPS is known or the announcement date has passed,
     * {@code UPCOMING} otherwise.
     */
    private EarningsEventStatus status;
    private BigDecimal estimatedEps;
    private BigDecimal reportedEps;
    private BigDecimal surprise;
    private BigDecimal surprisePercent;
    private BigDecimal estimatedRevenue;
    private BigDecimal reportedRevenue;
    /**
     * Currency of the amounts.
     */
    private String currency;
}
