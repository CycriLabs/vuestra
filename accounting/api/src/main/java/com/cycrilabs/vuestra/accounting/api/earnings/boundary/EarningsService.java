package com.cycrilabs.vuestra.accounting.api.earnings.boundary;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;

/**
 * Reads the stored earnings of the watched and held securities; see
 * {@link EarningsSyncService} for their synchronization.
 */
public interface EarningsService {
    /**
     * The earnings calendar of the period and scope of the filter: by default from three months
     * before to three months after today, for the watched and the held securities.
     *
     * @throws IllegalArgumentException if the period ends before it starts
     */
    EarningsCalendarDTO calendar(EarningsCalendarFilterDTO filter);
}
