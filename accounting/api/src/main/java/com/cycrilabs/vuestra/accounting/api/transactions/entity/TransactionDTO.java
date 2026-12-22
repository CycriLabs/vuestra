package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * Data transfer object for a transaction.
 */
@Getter
@Setter
@NoArgsConstructor
public class TransactionDTO extends BaseDTO {
    /**
     * Internal unique identifier of the transaction. Can be used to reference it in the system.
     */
    private UUID id;
    /**
     * Internal unique identifier of the account the transaction belongs to.
     */
    private UUID accountId;
    /**
     * Financial meaning of the transaction.
     */
    private TransactionKind kind;
    /**
     * Transaction status.
     */
    private TransactionStatus status;
    /**
     * Transaction category. Transactions can be grouped by this category.
     */
    private CategoryDTO category;
    /**
     * A merchant that is related to this transaction.
     */
    private MerchantDTO merchant;
    /**
     * Transaction description. Can be any arbitrary string.
     */
    private String description;
    /**
     * Transaction amount. The sum of the amounts of the items must match this amount.
     */
    private BigDecimal amount;
    /**
     * Day of the transaction.
     */
    private LocalDate date;
    /**
     * Local time of the transaction without a time zone; empty if it is not known.
     */
    private LocalTime time;
    /**
     * ISO 4217 currency code of the amount; this is the currency of the account.
     */
    private String currency;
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
     * Attributes changed manually ({@code category}, {@code merchant}, {@code excluded},
     * {@code kind}); rules never overwrite them.
     */
    private Set<String> lockedAttributes;
    /**
     * List of items that represent the amount of the transaction.
     */
    private List<TransactionItemDTO> items;
}
