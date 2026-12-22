package com.cycrilabs.vuestra.accounting.core.earnings.control;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.earnings.boundary.EarningsService;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarDTO;
import com.cycrilabs.vuestra.accounting.api.earnings.entity.EarningsCalendarFilterDTO;
import com.cycrilabs.vuestra.accounting.core.accounts.boundary.AccountsRepository;
import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;

@RequiredArgsConstructor
@Transactional(dontRollbackOn = IllegalArgumentException.class)
@RequestScoped
public class EarningsServiceImpl implements EarningsService {
    private final EarningsCalendarBuilder builder;
    private final AccountsRepository accountsRepository;

    @Override
    public EarningsCalendarDTO calendar(final EarningsCalendarFilterDTO filter,
            final AccessContext context) {
        return builder.build(filter == null ? new EarningsCalendarFilterDTO() : filter,
                accountsRepository.findAccessibleIds(context, Permission.READ));
    }
}
