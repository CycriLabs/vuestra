package com.cycrilabs.vuestra.accounting.api.transactions.entity;

import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateTransactionDTO {
    private TransactionStatus status;
    /**
     * Financial meaning of the transaction, e.g. to mark an expense as one-time.
     */
    private TransactionKind kind;
    private UUID categoryId;
    private UUID merchantId;
    /**
     * Removes the category; a {@code null} category ID leaves it unchanged.
     */
    private boolean clearCategory;
    /**
     * Removes the merchant; a {@code null} merchant ID leaves it unchanged.
     */
    private boolean clearMerchant;
    /**
     * Free-text notes.
     */
    private String notes;
    /**
     * Excluded transactions count for the account balance, but are ignored in reports and
     * budgets.
     */
    private Boolean excluded;
    /**
     * List of transaction items to update the existing ones. If the transaction is already in
     * status FINAL, the items must be balanced. If the transaction is in status DRAFT, the items
     * must not be balanced.
     * Items in the list that have an ID related to an existing item will update that item. Items
     * without an ID will be added to the transaction. All existing items that are not in the list
     * will be removed from the transaction.
     */
    private List<UpdateTransactionItemDTO> items;
}
