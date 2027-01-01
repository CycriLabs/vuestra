package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.text.MessageFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Rules for correcting a draft transaction before it is applied. The draft may be unbalanced
 * afterward, as the balance is checked when it is applied.
 */
final class DraftTransactionCorrection {
    private DraftTransactionCorrection() {
    }

    /**
     * Checks the correction without changing the transaction.
     *
     * @throws InvalidTransactionException if the transaction is not a draft, or an item is not part
     *                                     of it or listed twice
     */
    static void validate(final Transaction transaction, final UpdateDraftTransactionDTO payload) {
        if (transaction.getStatus() != TransactionStatus.DRAFT) {
            throw new InvalidTransactionException(MessageFormat.format(
                    "Transaction with ID \"{0}\" is not a draft.", transaction.getId()));
        }

        final Set<UUID> itemIds = transaction.getItems()
                .stream()
                .map(BaseEntity::getId)
                .collect(Collectors.toSet());
        final Set<UUID> listedIds = new HashSet<>();
        for (final UpdateDraftTransactionItemDTO item : itemsOf(payload)) {
            if (!itemIds.contains(item.getId())) {
                throw new InvalidTransactionException(MessageFormat.format(
                        "Item with ID \"{0}\" is not part of the transaction.", item.getId()));
            }
            if (!listedIds.add(item.getId())) {
                throw new InvalidTransactionException(MessageFormat.format(
                        "Item with ID \"{0}\" is listed more than once.", item.getId()));
            }
        }
    }

    /**
     * Applies a correction that was checked with {@link #validate}.
     */
    static void apply(final Transaction transaction, final UpdateDraftTransactionDTO payload) {
        if (payload.getDate() != null) {
            transaction.setDate(payload.getDate());
        }
        if (payload.getDescription() != null) {
            changeDescription(transaction, payload.getDescription());
        }
        if (payload.getAmount() != null) {
            transaction.setAmount(payload.getAmount());
        }
        changeItemAmounts(transaction, payload);
    }

    private static void changeDescription(final Transaction transaction,
            final String description) {
        final List<TransactionItem> items = transaction.getItems();
        if (items.size() == 1 && Objects.equals(items.getFirst().getDescription(),
                transaction.getName())) {
            items.getFirst().setDescription(description);
        }
        transaction.setName(description);
    }

    private static void changeItemAmounts(final Transaction transaction,
            final UpdateDraftTransactionDTO payload) {
        final List<TransactionItem> items = transaction.getItems();
        final List<UpdateDraftTransactionItemDTO> changes = itemsOf(payload);
        if (changes.isEmpty()) {
            // with several items nobody knows which one is wrong, so they stay as they are
            if (payload.getAmount() != null && items.size() == 1) {
                items.getFirst().setAmount(payload.getAmount());
            }
            return;
        }

        final Map<UUID, TransactionItem> itemsById = items.stream()
                .collect(Collectors.toMap(BaseEntity::getId, Function.identity()));
        changes.forEach(change -> itemsById.get(change.getId()).setAmount(change.getAmount()));
    }

    private static List<UpdateDraftTransactionItemDTO> itemsOf(
            final UpdateDraftTransactionDTO payload) {
        return payload.getItems() == null ? List.of() : payload.getItems();
    }
}
