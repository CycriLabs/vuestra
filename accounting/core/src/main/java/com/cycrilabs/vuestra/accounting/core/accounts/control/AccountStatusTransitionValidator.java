package com.cycrilabs.vuestra.accounting.core.accounts.control;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.AccountStatus;
import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;

/**
 * Validates account status transitions. Accounts are never deleted; closing an account is final
 * so that its history is preserved.
 */
@ApplicationScoped
public class AccountStatusTransitionValidator {
    private static final Map<AccountStatus, Set<AccountStatus>> TRANSITION_RULES =
            Map.ofEntries(
                    Map.entry(AccountStatus.ACTIVE,
                            Set.of(AccountStatus.INACTIVE, AccountStatus.CLOSED)),
                    Map.entry(AccountStatus.INACTIVE,
                            Set.of(AccountStatus.ACTIVE, AccountStatus.CLOSED)),
                    Map.entry(AccountStatus.CLOSED, Collections.emptySet())
            );

    /**
     * Validates if the transition from the current status of the account to the new status is
     * allowed. Keeping the current status is always allowed.
     *
     * @param account the account with the current status
     * @param status the new status
     * @throws InvalidAccountException if the transition is not allowed
     */
    public void validateTransition(final Account account, final AccountStatus status) {
        if (status == null || account == null || status == account.getStatus()) {
            return;
        }

        if (!TRANSITION_RULES.getOrDefault(account.getStatus(), Set.of()).contains(status)) {
            throw new InvalidAccountException(
                    "Invalid status transition for account " + account.getId() + ": "
                            + account.getStatus() + " -> " + status);
        }
    }
}
