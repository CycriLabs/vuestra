package com.cycrilabs.vuestra.accounting.core.earnings.entity;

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
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsAnnouncementTiming;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsEventStatus;
import com.cycrilabs.vuestra.accounting.core.earnings.control.EarningsMerge;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Earnings announcement of a security for a fiscal quarter, upcoming or reported, read from an
 * earnings data provider; the fields are those of {@link EarningsEventDTO}. An event is updated
 * by later reads of the same quarter by the rules of {@link EarningsMerge}, but never deleted by
 * them, so the data survives failures and gaps of the provider.
 */
@Getter
@Setter
@Entity
@Table(name = "earnings_events")
@NamedQuery(name = EarningsEvent.FIND_BY_SECURITY, query = """
        SELECT e FROM EarningsEvent e
        WHERE e.security.id = :securityId
        ORDER BY e.announcementDate""")
@NamedQuery(name = EarningsEvent.FIND_ANNOUNCED_IN, query = """
        SELECT e FROM EarningsEvent e JOIN FETCH e.security
        WHERE e.security.id IN :securityIds
            AND e.announcementDate >= :start AND e.announcementDate <= :end
        ORDER BY e.announcementDate, e.security.ticker""")
@NamedQuery(name = EarningsEvent.FIND_SECURITY_IDS_WITH_EVENTS, query = """
        SELECT DISTINCT e.security.id FROM EarningsEvent e
        WHERE e.security.id IN :securityIds""")
@NamedQuery(name = EarningsEvent.DELETE_BY_SECURITY,
        query = "DELETE FROM EarningsEvent e WHERE e.security = :security")
public class EarningsEvent extends BaseEntity {
    public static final String FIND_BY_SECURITY = "EarningsEvent.findBySecurity";
    public static final String FIND_ANNOUNCED_IN = "EarningsEvent.findAnnouncedIn";
    public static final String FIND_SECURITY_IDS_WITH_EVENTS =
            "EarningsEvent.findSecurityIdsWithEvents";
    public static final String DELETE_BY_SECURITY = "EarningsEvent.deleteBySecurity";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_earnings_events_security"))
    private Security security;
    private LocalDate fiscalPeriodEnd;
    private Integer fiscalYear;
    private Integer fiscalQuarter;
    @NotNull
    private LocalDate announcementDate;
    @NotNull
    @Enumerated(EnumType.STRING)
    private EarningsAnnouncementTiming announcementTiming;
    @Column(precision = 19, scale = 6)
    private BigDecimal estimatedEps;
    @Column(precision = 19, scale = 6)
    private BigDecimal reportedEps;
    @Column(precision = 19, scale = 6)
    private BigDecimal surprise;
    @Column(precision = 19, scale = 6)
    private BigDecimal surprisePercent;
    @Column(precision = 24, scale = 2)
    private BigDecimal estimatedRevenue;
    @Column(precision = 24, scale = 2)
    private BigDecimal reportedRevenue;
    /**
     * Currency of the amounts; the currency of the security if the provider did not tell it.
     */
    @NotNull
    @Column(length = 3)
    private String currency;
    /**
     * Status as read from the provider; a reported event is never turned back into an upcoming
     * one.
     */
    @NotNull
    @Enumerated(EnumType.STRING)
    private EarningsEventStatus status;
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
     * Whether the reported earnings are known.
     */
    public boolean isReported() {
        return reportedEps != null;
    }
}
