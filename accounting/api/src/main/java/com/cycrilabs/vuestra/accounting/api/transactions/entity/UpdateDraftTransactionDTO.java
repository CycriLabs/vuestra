package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Corrections of a draft transaction. Fields that are {@code null} leave the value unchanged.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateDraftTransactionDTO {
    @NotNull
    private UUID transactionId;
    /**
     * Day of the transaction.
     */
    private LocalDate date;
    /**
     * Transaction amount in the currency of the account, negative for an expense. If the
     * transaction has a single item and {@link #items} is empty, the item gets the amount too.
     */
    private BigDecimal amount;
    /**
     * Transaction description. A single item that had the previous description gets it too.
     */
    @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
    private String description;
    /**
     * New amounts of existing items. Items that are not in the list stay unchanged, and an empty
     * list is the same as no list. The items do not need to add up to the amount of the
     * transaction before the draft is applied.
     */
    private List<@NotNull @Valid UpdateDraftTransactionItemDTO> items;
}
