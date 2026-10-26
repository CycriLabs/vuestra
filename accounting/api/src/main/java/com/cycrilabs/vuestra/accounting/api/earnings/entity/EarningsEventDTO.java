package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.validation.constraints.IsoCurrency;

/**
 * Earnings announcement of a security for a fiscal quarter, upcoming or reported, as read from an
 * earnings data provider. Providers identify the quarter differently: by the last day of the
 * quarter ({@link #fiscalPeriodEnd}), by fiscal year and quarter or by both, so all of them are
 * optional.
 */
@Getter
@Setter
@NoArgsConstructor
public class EarningsEventDTO {
    /**
     * The security; left to the caller by providers.
     */
    private UUID securityId;
    /**
     * Last day of the fiscal quarter; {@code null} if unknown.
     */
    private LocalDate fiscalPeriodEnd;
    /**
     * Fiscal year of the quarter, which differs from the calendar year for some companies, e.g.
     * Apple; {@code null} if unknown.
     */
    private Integer fiscalYear;
    /**
     * Fiscal quarter, 1 to 4; {@code null} if unknown.
     */
    @Min(1)
    @Max(4)
    private Integer fiscalQuarter;
    /**
     * Day the earnings are or were announced.
     */
    @NotNull
    private LocalDate announcementDate;
    @NotNull
    private EarningsAnnouncementTiming announcementTiming = EarningsAnnouncementTiming.UNKNOWN;
    /**
     * Earnings per share expected by analysts in the {@link #currency}; {@code null} if unknown.
     */
    private BigDecimal estimatedEps;
    /**
     * Reported earnings per share in the {@link #currency}; {@code null} until reported.
     */
    private BigDecimal reportedEps;
    /**
     * Reported minus estimated earnings per share; {@code null} if either is unknown.
     */
    private BigDecimal surprise;
    /**
     * {@link #surprise} in percent of the estimate, e.g. {@code 2.43} for 2.43 %; {@code null}
     * if unknown.
     */
    private BigDecimal surprisePercent;
    /**
     * Revenue of the quarter expected by analysts in the {@link #currency}; {@code null} if
     * unknown or not told by the provider.
     */
    private BigDecimal estimatedRevenue;
    /**
     * Reported revenue of the quarter in the {@link #currency}; {@code null} until reported or
     * if not told by the provider.
     */
    private BigDecimal reportedRevenue;
    /**
     * ISO 4217 code of the currency of the amounts; {@code null} if the provider does not tell
     * it, the currency of the security is assumed then.
     */
    @IsoCurrency
    private String currency;
    @NotNull
    private EarningsEventStatus status;

    /**
     * The fiscal quarter as label, e.g. {@code Q3 2026}; {@code null} if fiscal year or quarter
     * is unknown.
     */
    public String fiscalPeriod() {
        return fiscalPeriod(fiscalYear, fiscalQuarter);
    }

    /**
     * The fiscal quarter as label, e.g. {@code Q3 2026}; {@code null} if fiscal year or quarter
     * is unknown.
     */
    public static String fiscalPeriod(final Integer fiscalYear, final Integer fiscalQuarter) {
        return fiscalYear == null || fiscalQuarter == null
               ? null
               : "Q" + fiscalQuarter + " " + fiscalYear;
    }
}
