package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.categories.boundary.CategoriesService;
import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.boundary.MerchantsService;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidStatusTransitionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateTransactionDTO;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Validates transaction data. Contains methods to validate transaction amount and items that are
 * too complex to be validated using bean validation.
 */
@RequiredArgsConstructor
@RequestScoped
public class TransactionValidator {
    private final TransactionStatusTransitionValidator transitionValidator;
    private final CategoriesService categoriesController;
    private final MerchantsService merchantsController;

    /**
     * Validates the transaction data.
     *
     * @param payload the transaction data to validate
     * @throws DataNotFoundException       thrown if a category or merchant does not exist
     * @throws InvalidTransactionException thrown if the transaction is not balanced
     */
    public void validate(final CreateTransactionDTO payload) throws DataNotFoundException {
        validateCategoriesExist(payload);
        validateBalance(payload);
    }

    /**
     * Validates the transaction data.
     *
     * @param payload the transaction data to validate
     * @param transaction the existing transaction entity
     * @throws DataNotFoundException            thrown if a category or merchant does not exist
     * @throws InvalidStatusTransitionException thrown if the status transition is not allowed
     * @throws InvalidTransactionException      thrown if the transaction is not balanced or an
     *                                          attribute is set and cleared at once
     */
    public void validate(final UpdateTransactionDTO payload, final Transaction transaction)
            throws DataNotFoundException {
        transitionValidator.validateTransition(transaction, payload.getStatus());

        if (payload.isClearCategory() && payload.getCategoryId() != null) {
            throw new InvalidTransactionException("Category cannot be set and cleared at once");
        }
        if (payload.isClearMerchant() && payload.getMerchantId() != null) {
            throw new InvalidTransactionException("Merchant cannot be set and cleared at once");
        }

        if (payload.getCategoryId() != null) {
            final Map<UUID, CategoryDTO> categories = categoriesController.readAllAsMap();
            if (!categories.containsKey(payload.getCategoryId())) {
                throw new DataNotFoundException("Transaction category does not exist");
            }
        }

        if (payload.getMerchantId() != null) {
            final Map<UUID, MerchantDTO> merchants = merchantsController.readAllAsMap();
            if (!merchants.containsKey(payload.getMerchantId())) {
                throw new DataNotFoundException("Merchant does not exist");
            }
        }
    }

    /**
     * Validates that the transaction items have categories.
     *
     * @param payload the transaction data to validate
     * @throws DataNotFoundException thrown if a category does not exist
     */
    private void validateCategoriesExist(final CreateTransactionDTO payload)
            throws DataNotFoundException {
        final Map<UUID, CategoryDTO> categories = categoriesController.readAllAsMap();

        if (payload.getCategoryId() != null && !categories.containsKey(payload.getCategoryId())) {
            throw new DataNotFoundException("Transaction category does not exist");
        }

        final Optional<UUID> itemsWithMissingCategories = payload.getItems()
                .stream()
                .map(CreateTransactionItemDTO::getCategoryId)
                .filter(categoryId -> categoryId != null && !categories.containsKey(categoryId))
                .findAny();
        if (itemsWithMissingCategories.isPresent()) {
            throw new DataNotFoundException("Transaction item category does not exist");
        }
    }

    /**
     * Validates that the transaction amount matches the sum of the items.
     *
     * @param payload the transaction data to validate
     * @throws InvalidTransactionException thrown if the transaction is not balanced
     */
    private void validateBalance(final CreateTransactionDTO payload) {
        if (payload.getStatus() == TransactionStatus.DRAFT) {
            return;
        }

        final Optional<BigDecimal> itemAmountSum = payload.getItems()
                .stream()
                .map(CreateTransactionItemDTO::getAmount)
                .reduce(BigDecimal::add);
        if (itemAmountSum.isPresent() && itemAmountSum.get().compareTo(payload.getAmount()) != 0) {
            throw new InvalidTransactionException(
                    "Transaction amount does not match the sum of the transaction items");
        }
    }

    /**
     * Checks that the transaction amount matches the sum of the items.
     *
     * @param entity the transaction to check
     * @param skipDraft if true, the transaction is not checked for balance if it is in draft status
     * @return true if the transaction is balanced, false otherwise
     */
    public static boolean isBalanced(final Transaction entity, final boolean skipDraft) {
        if (skipDraft && entity.getStatus() == TransactionStatus.DRAFT) {
            return true;
        }

        final BigDecimal itemAmountSum = entity.getItems()
                .stream()
                .map(TransactionItem::getAmount)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
        return itemAmountSum.compareTo(entity.getAmount()) == 0;
    }

    /**
     * Validates that the transaction amount matches the sum of the items.
     *
     * @param entity the transaction to check
     * @throws InvalidTransactionException if the transaction is not balanced
     */
    public static void validateBalance(final Transaction entity) {
        validateBalance(entity, false);
    }

    /**
     * Validates that the transaction amount matches the sum of the items.
     *
     * @param entity the transaction to check
     * @param skipDraft if true, the transaction is not checked for balance if it is in draft status
     * @throws InvalidTransactionException if the transaction is not balanced
     */
    public static void validateBalance(final Transaction entity, final boolean skipDraft) {
        if (!isBalanced(entity, skipDraft)) {
            throw new InvalidTransactionException(
                    "Transaction amount does not match the sum of the transaction items");
        }
    }
}
