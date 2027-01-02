package com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task;

import jakarta.ws.rs.BadRequestException;

import com.cycrilabs.vuestra.accounting.api.accounts.entity.InvalidAccountException;
import com.cycrilabs.vuestra.accounting.api.budgets.entity.InvalidBudgetException;
import com.cycrilabs.vuestra.accounting.api.categories.entity.InvalidCategoryException;
import com.cycrilabs.vuestra.accounting.api.exchangerates.entity.MissingExchangeRateException;
import com.cycrilabs.vuestra.accounting.api.investments.entity.InvalidInvestmentException;
import com.cycrilabs.vuestra.accounting.api.rules.entity.InvalidRuleException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transfers.entity.InvalidTransferException;
import com.cycrilabs.vuestra.accounting.api.valuations.entity.InvalidValuationException;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.InvalidStatusTransition;
import com.cycrilabs.vuestra.service.api.exception.AbstractEntityException;

/**
 * Translates the exceptions of our services that a task did not handle itself and whose messages
 * are written for the user, such as missing data, a name that is taken or a violated rule.
 * Otherwise they would be answered like an unexpected error, without their message.
 * <p>
 * Exceptions that a resource answers itself, e.g. with HTTP 403 or 409 or with details, are not
 * translated.
 */
final class ExpectedExceptions {
    private ExpectedExceptions() {
    }

    /**
     * Returns a {@link BadRequestException} with the message of an expected exception, every other
     * exception unchanged. It is no validation error of the process, because that would commit what
     * earlier tasks have stored if no boundary event catches it.
     */
    static Exception translate(final Exception exception) {
        return isExpected(exception)
               ? new BadRequestException(exception.getMessage(), exception)
               : exception;
    }

    private static boolean isExpected(final Exception exception) {
        return switch (exception) {
            case final AbstractEntityException e -> true;
            case final InvalidStatusTransition e -> true;
            case final InvalidAccountException e -> true;
            case final InvalidBudgetException e -> true;
            case final InvalidCategoryException e -> true;
            case final InvalidInvestmentException e -> true;
            case final InvalidRuleException e -> true;
            case final InvalidStatusTransitionException e -> true;
            case final InvalidTransactionException e -> true;
            case final InvalidTransferException e -> true;
            case final InvalidValuationException e -> true;
            case final MissingExchangeRateException e -> true;
            default -> false;
        };
    }
}
