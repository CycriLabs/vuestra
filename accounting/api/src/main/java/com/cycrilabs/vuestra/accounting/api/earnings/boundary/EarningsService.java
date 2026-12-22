package com.cycrilabs.vuestra.accounting.api.earnings.boundary;

import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;

/**
 * Reads the stored earnings of the watched and held securities; see
 * {@link EarningsSyncService} for their synchronization.
 */
public interface EarningsService {
    /**
     * The earnings calendar of the period and scope of the filter: by default from three months
     * before to three months after today, for the watched securities and
     * the ones held in accounts the context may read.
     *
     * @throws IllegalArgumentException if the period ends before it starts
     */
    EarningsCalendarDTO calendar(EarningsCalendarFilterDTO filter, AccessContext context);
}
