package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;

/**
 * Normalizes the transaction payload.
 */
@RequestScoped
public class TransactionNormalizer {
    /**
     * Normalizes the transaction payload.
     *
     * @param payload the transaction payload
     */
    public void normalize(final CreateTransactionDTO payload) {
        normalizeEmptyItems(payload);
        normalizeKind(payload);
    }

    /**
     * Transactions without a kind are regular income or expenses.
     *
     * @param payload the transaction payload
     */
    private void normalizeKind(final CreateTransactionDTO payload) {
        if (payload.getKind() == null) {
            payload.setKind(TransactionKind.STANDARD);
        }
    }

    /**
     * Checks whether the items are empty. If this is the case, an item is derived from the
     * transaction.
     *
     * @param payload the transaction payload
     */
    private void normalizeEmptyItems(final CreateTransactionDTO payload) {
        if (payload.getItems() == null || payload.getItems().isEmpty()) {
            payload.setItems(deriveItemFromTransaction(payload));
        }
    }

    /**
     * Creates a list of transactions items with one entry derived from the transaction.
     *
     * @param payload the transaction payload
     * @return the derived item list
     */
    private List<CreateTransactionItemDTO> deriveItemFromTransaction(
            final CreateTransactionDTO payload) {
        final CreateTransactionItemDTO item = new CreateTransactionItemDTO();
        item.setAmount(payload.getAmount());
        item.setDescription(payload.getDescription());
        item.setCategoryId(payload.getCategoryId());
        return List.of(item);
    }
}
