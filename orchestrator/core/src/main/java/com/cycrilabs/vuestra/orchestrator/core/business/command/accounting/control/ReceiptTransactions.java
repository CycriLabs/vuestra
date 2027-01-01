package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import jakarta.ws.rs.BadRequestException;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptItemDTO;

/**
 * Maps a parsed receipt to a draft transaction. The AI model leaves out what it cannot read, so
 * every value of the receipt can be missing.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReceiptTransactions {
    static final String DEFAULT_DESCRIPTION = "Receipt";

    /**
     * Creates the payload for a draft transaction.
     *
     * @param receipt the parsed receipt
     * @param today   the date of the draft if the receipt has none
     * @return the payload; its items are empty if the receipt has none
     * @throws BadRequestException if the total or the amount of an item is missing
     */
    public static CreateTransactionDTO toDraft(final ReceiptDTO receipt, final LocalDate today) {
        // TODO: what to do with the category of the receipt and its items?
        final CreateTransactionDTO transaction = new CreateTransactionDTO();
        transaction.setKind(TransactionKind.STANDARD);
        transaction.setStatus(TransactionStatus.DRAFT);
        transaction.setAmount(negate(receipt.getAmount(), "The receipt has no total amount."));
        transaction.setDescription(descriptionOf(receipt));
        transaction.setDate(receipt.getDate() == null ? today : receipt.getDate());
        transaction.setTime(receipt.getTime());
        transaction.setItems(itemsOf(receipt));
        return transaction;
    }

    private static String descriptionOf(final ReceiptDTO receipt) {
        final String description = receipt.getDescription();
        return description == null || description.isBlank() ? DEFAULT_DESCRIPTION : description;
    }

    private static List<CreateTransactionItemDTO> itemsOf(final ReceiptDTO receipt) {
        if (receipt.getItems() == null) {
            return List.of();
        }
        return receipt.getItems().stream().map(ReceiptTransactions::toItem).toList();
    }

    private static CreateTransactionItemDTO toItem(final ReceiptItemDTO receiptItem) {
        final CreateTransactionItemDTO item = new CreateTransactionItemDTO();
        item.setAmount(negate(receiptItem.getAmount(), "An item of the receipt has no amount."));
        item.setDescription(receiptItem.getDescription());
        return item;
    }

    private static BigDecimal negate(final BigDecimal amount, final String missingMessage) {
        if (amount == null) {
            throw new BadRequestException(missingMessage);
        }
        return amount.negate();
    }
}
