package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data transfer object for a transfer transaction. A transfer transaction is a transaction where
 * money is taken from one account and added to another account. The operation will result in two
 * transactions: one debit transaction on the source account, and one credit transaction with the
 * same amount on the target account.
 */
@Getter
@Setter
@NoArgsConstructor
public class TransferTransactionDTO {
    /**
     * Account ID from which the money is taken.
     */
    @NotNull
    private UUID fromAccountId;
    /**
     * Account ID to which the money is added.
     */
    @NotNull
    private UUID toAccountId;
    /**
     * Transaction category. Can be any arbitrary string. Transactions can be grouped by this
     * category.
     */
    private UUID categoryId;
    /**
     * Transaction description. Can be any arbitrary string.
     */
    @NotNull
    private String description;
    /**
     * Amount taken from the source account, in the currency of the source account. The sign is
     * ignored.
     */
    @NotNull
    private BigDecimal amount;
    /**
     * Amount added to the target account, in the currency of the target account. Required if
     * the currencies of the accounts differ; otherwise the {@link #amount} is used.
     */
    private BigDecimal toAmount;
    /**
     * Notes of the transfer.
     */
    private String notes;
    /**
     * Day of the transaction.
     */
    @NotNull
    private LocalDate date;
    /**
     * Local time of the transaction without a time zone; empty if it is not known.
     */
    private LocalTime time;
    /**
     * Creator of the transaction.
     */
    private String creator;
}
