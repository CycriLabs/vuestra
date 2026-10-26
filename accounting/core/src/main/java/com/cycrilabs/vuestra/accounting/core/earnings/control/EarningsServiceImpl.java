package com.cycrilabs.vuestra.accounting.core.earnings.control;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = IllegalArgumentException.class)
@RequestScoped
public class EarningsServiceImpl implements EarningsService {
    private final EarningsCalendarBuilder builder;

    @Override
    public EarningsCalendarDTO calendar(final EarningsCalendarFilterDTO filter) {
        return builder.build(filter == null ? new EarningsCalendarFilterDTO() : filter);
    }
}
