package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import jakarta.ws.rs.BadRequestException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptItemDTO;

class ReceiptTransactionsTest {
    private static final LocalDate TODAY = LocalDate.of(2026, 3, 14);

    private static ReceiptDTO receipt() {
        final ReceiptDTO receipt = new ReceiptDTO();
        receipt.setDescription("Corner Shop");
        receipt.setAmount(new BigDecimal("12.50"));
        receipt.setDate(LocalDate.of(2026, 2, 1));
        receipt.setTime(LocalTime.of(9, 30));
        receipt.setItems(List.of(item("Bread", "4.50"), item("Cheese", "8.00")));
        return receipt;
    }

    private static ReceiptItemDTO item(final String description, final String amount) {
        final ReceiptItemDTO item = new ReceiptItemDTO();
        item.setDescription(description);
        item.setAmount(amount == null ? null : new BigDecimal(amount));
        return item;
    }

    private static CreateTransactionDTO toDraft(final ReceiptDTO receipt) {
        return ReceiptTransactions.toDraft(receipt, TODAY);
    }

    @Test
    void aCompleteReceiptIsPassedOnWithNegatedAmounts() {
        final CreateTransactionDTO draft = toDraft(receipt());

        assertThat(draft.getStatus()).isEqualTo(TransactionStatus.DRAFT);
        assertThat(draft.getKind()).isEqualTo(TransactionKind.STANDARD);
        assertThat(draft.getDescription()).isEqualTo("Corner Shop");
        assertThat(draft.getAmount()).isEqualByComparingTo("-12.50");
        assertThat(draft.getDate()).isEqualTo(LocalDate.of(2026, 2, 1));
        assertThat(draft.getTime()).isEqualTo(LocalTime.of(9, 30));
        assertThat(draft.getItems()).extracting(CreateTransactionItemDTO::getDescription)
                .containsExactly("Bread", "Cheese");
        assertThat(draft.getItems()).extracting(CreateTransactionItemDTO::getAmount)
                .containsExactly(new BigDecimal("-4.50"), new BigDecimal("-8.00"));
    }

    @Test
    void withoutADateTheDraftGetsTheCurrentDayAndNoTime() {
        final ReceiptDTO receipt = receipt();
        receipt.setDate(null);
        receipt.setTime(null);

        final CreateTransactionDTO draft = toDraft(receipt);

        assertThat(draft.getDate()).isEqualTo(TODAY);
        assertThat(draft.getTime()).isNull();
    }

    @Test
    void aTimeIsPassedOnWithoutADate() {
        final ReceiptDTO receipt = receipt();
        receipt.setDate(null);

        assertThat(toDraft(receipt).getTime()).isEqualTo(LocalTime.of(9, 30));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = "   ")
    void withoutADescriptionTheDraftGetsAFixedOne(final String description) {
        final ReceiptDTO receipt = receipt();
        receipt.setDescription(description);

        assertThat(toDraft(receipt).getDescription()).isEqualTo("Receipt");
    }

    @Test
    void aMissingDescriptionOfAnItemIsPassedOn() {
        final ReceiptDTO receipt = receipt();
        receipt.setItems(List.of(item(null, "12.50")));

        assertThat(toDraft(receipt).getItems()).singleElement()
                .extracting(CreateTransactionItemDTO::getDescription).isNull();
    }

    @Test
    void aReceiptWithoutATotalIsRejected() {
        final ReceiptDTO receipt = receipt();
        receipt.setAmount(null);

        assertThatExceptionOfType(BadRequestException.class).isThrownBy(() -> toDraft(receipt))
                .withMessage("The receipt has no total amount.");
    }

    @Test
    void aReceiptWithAnItemWithoutAnAmountIsRejected() {
        final ReceiptDTO receipt = receipt();
        receipt.setItems(List.of(item("Bread", "12.50"), item("Cheese", null)));

        assertThatExceptionOfType(BadRequestException.class).isThrownBy(() -> toDraft(receipt))
                .withMessage("An item of the receipt has no amount.");
    }

    @Test
    void zeroIsAnAmount() {
        final ReceiptDTO receipt = receipt();
        receipt.setAmount(BigDecimal.ZERO);
        receipt.setItems(List.of(item("Voucher", "0")));

        final CreateTransactionDTO draft = toDraft(receipt);

        assertThat(draft.getAmount()).isZero();
        assertThat(draft.getItems()).singleElement()
                .extracting(CreateTransactionItemDTO::getAmount).isEqualTo(BigDecimal.ZERO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void withoutItemsTheDraftHasAnEmptyList(final List<ReceiptItemDTO> items) {
        final ReceiptDTO receipt = receipt();
        receipt.setItems(items);

        assertThat(toDraft(receipt).getItems()).isEmpty();
    }
}
