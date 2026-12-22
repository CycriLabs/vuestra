package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Data transfer object for creating a transaction.
 */
@Getter
@Setter
@NoArgsConstructor
public class CreateTransactionDTO {
    /**
     * Financial meaning of the transaction; {@link TransactionKind#STANDARD} if not provided.
     */
    private TransactionKind kind;
    /**
     * Transaction status.
     */
    @NotNull
    private TransactionStatus status;
    /**
     * Transaction category. Transactions can be grouped by this category.
     */
    private UUID categoryId;
    /**
     * Transaction description. Can be any arbitrary string.
     */
    @NotBlank
    private String description;
    /**
     * Transaction amount. The sum of the amounts of the items must match this amount.
     */
    @NotNull
    private BigDecimal amount;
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
     * Free-text notes.
     */
    private String notes;
    /**
     * Excluded transactions count for the account balance, but are ignored in reports and
     * budgets.
     */
    private boolean excluded;
    /**
     * Transaction items. Each item represents a part of the transaction amount. The sum of the
     * amounts of the items must match the transaction amount. If no transaction item is provided,
     * one transaction item is derived based on the transaction.
     */
    private List<@Valid CreateTransactionItemDTO> items;
    /**
     * Creator of the transaction.
     */
    @NotNull
    private String creator;
}
