package com.cycrilabs.vuestra.accounting.api.earnings.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Stored earnings announcements of the watched and held securities in a period; the provider is
 * never called for it.
 */
@Getter
@Setter
@NoArgsConstructor
public class EarningsCalendarDTO {
    /**
     * First announcement day, included.
     */
    private LocalDate from;
    /**
     * Last announcement day, included.
     */
    private LocalDate to;
    private EarningsScope scope;
    /**
     * Announcements of the securities of the scope in the period, ordered by announcement date
     * and ticker; one per security and fiscal quarter, a security that is watched and held is
     * flagged as both.
     */
    private List<EarningsCalendarEventDTO> events = new ArrayList<>();
    /**
     * Securities of the scope without any stored announcement, ordered by ticker.
     */
    private List<EarningsSecurityDTO> securitiesWithoutData = new ArrayList<>();
    /**
     * Latest successful earnings synchronization of any security; {@code null} if never.
     */
    private LocalDateTime lastSuccessAt;
}
