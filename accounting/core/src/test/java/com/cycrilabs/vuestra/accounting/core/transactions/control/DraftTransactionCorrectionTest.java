package com.cycrilabs.vuestra.accounting.core.transactions.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.InvalidTransactionException;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.UpdateDraftTransactionItemDTO;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.TransactionItem;

class DraftTransactionCorrectionTest {
    private static final LocalDate DATE = LocalDate.of(2026, 3, 14);
    private static final LocalDate NEW_DATE = LocalDate.of(2026, 3, 10);

    private final UpdateDraftTransactionDTO payload = new UpdateDraftTransactionDTO();

    @Test
    void changesOnlyTheDate() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        payload.setDate(NEW_DATE);

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, NEW_DATE, "-10.00", "Supermarket");
        assertItem(draft, 0, "Supermarket", "-10.00");
    }

    @Test
    void changesOnlyTheAmountAlsoOfASingleItem() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        payload.setAmount(new BigDecimal("-12.50"));

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-12.50", "Supermarket");
        assertItem(draft, 0, "Supermarket", "-12.50");
    }

    @Test
    void changesOnlyTheDescriptionAlsoOfASingleItemThatHadIt() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        payload.setDescription("Bakery");

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-10.00", "Bakery");
        assertItem(draft, 0, "Bakery", "-10.00");
    }

    @Test
    void keepsTheOwnDescriptionOfASingleItem() {
        final Transaction draft = draft(item("Bread", "-10.00"));
        payload.setDescription("Bakery");

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-10.00", "Bakery");
        assertItem(draft, 0, "Bread", "-10.00");
    }

    @Test
    void changesAllFieldsTogether() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        payload.setDate(NEW_DATE);
        payload.setAmount(new BigDecimal("-12.50"));
        payload.setDescription("Bakery");

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, NEW_DATE, "-12.50", "Bakery");
        assertItem(draft, 0, "Bakery", "-12.50");
        assertThat(draft.getStatus()).isEqualTo(TransactionStatus.DRAFT);
    }

    @Test
    void keepsEverythingWithoutFields() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-10.00", "Supermarket");
        assertItem(draft, 0, "Supermarket", "-10.00");
    }

    @Test
    void aSingleItemInTheListDoesNotFollowTheAmount() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        payload.setAmount(new BigDecimal("-12.50"));
        payload.setItems(List.of(change(draft.getItems().getFirst().getId(), "-12.00")));

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-12.50", "Supermarket");
        assertItem(draft, 0, "Supermarket", "-12.00");
    }

    @Test
    void aSingleItemFollowsTheAmountWithAnEmptyList() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        payload.setAmount(new BigDecimal("-12.50"));
        payload.setItems(List.of());

        DraftTransactionCorrection.apply(draft, payload);

        assertItem(draft, 0, "Supermarket", "-12.50");
    }

    @Test
    void severalItemsStayWithoutAList() {
        assertSeveralItemsStay(null);
    }

    @Test
    void severalItemsStayWithAnEmptyList() {
        assertSeveralItemsStay(List.of());
    }

    private void assertSeveralItemsStay(final List<UpdateDraftTransactionItemDTO> items) {
        final Transaction draft = draft(item("Supermarket", "-7.50"), item("Milk", "-2.50"));
        payload.setAmount(new BigDecimal("-12.50"));
        payload.setDescription("Bakery");
        payload.setItems(items);

        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-12.50", "Bakery");
        assertThat(draft.getItems()).hasSize(2);
        assertItem(draft, 0, "Supermarket", "-7.50");
        assertItem(draft, 1, "Milk", "-2.50");
    }

    @Test
    void changesOnlyTheAmountsOfTheNamedItems() {
        final Category category = new Category();
        final TransactionItem milk = item("Milk", "-2.00");
        milk.setCategory(category);
        final Transaction draft = draft(item("Bread", "-7.50"), milk, item("Salt", "-0.50"));
        final List<TransactionItem> before = List.copyOf(draft.getItems());
        payload.setItems(List.of(change(milk.getId(), "-2.50")));

        DraftTransactionCorrection.validate(draft, payload);
        DraftTransactionCorrection.apply(draft, payload);

        assertTransaction(draft, DATE, "-10.00", "Supermarket");
        assertThat(draft.getItems()).containsExactlyElementsOf(before);
        assertItem(draft, 0, "Bread", "-7.50");
        assertItem(draft, 1, "Milk", "-2.50");
        assertItem(draft, 2, "Salt", "-0.50");
        assertThat(milk.getCategory()).isSameAs(category);
    }

    @Test
    void rejectsItemsThatAreNotPartOfTheTransaction() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        final UUID unknown = UUID.randomUUID();
        payload.setItems(List.of(change(draft.getItems().getFirst().getId(), "-1.00"),
                change(unknown, "-2.00")));

        assertThatThrownBy(() -> DraftTransactionCorrection.validate(draft, payload))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Item with ID \"" + unknown + "\" is not part of the transaction.");

        assertItem(draft, 0, "Supermarket", "-10.00");
    }

    @Test
    void rejectsItemsThatAreListedTwice() {
        final Transaction draft = draft(item("Supermarket", "-10.00"));
        final UUID id = draft.getItems().getFirst().getId();
        payload.setItems(List.of(change(id, "-1.00"), change(id, "-2.00")));

        assertThatThrownBy(() -> DraftTransactionCorrection.validate(draft, payload))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessage("Item with ID \"" + id + "\" is listed more than once.");

        assertItem(draft, 0, "Supermarket", "-10.00");
    }

    @ParameterizedTest
    @EnumSource(value = TransactionStatus.class, names = "DRAFT", mode = EnumSource.Mode.EXCLUDE)
    void rejectsTransactionsThatAreNotDrafts(final TransactionStatus status) {
        final Transaction transaction = draft(item("Supermarket", "-10.00"));
        transaction.setStatus(status);

        assertThatThrownBy(() -> DraftTransactionCorrection.validate(transaction, payload))
                .isInstanceOf(InvalidTransactionException.class)
                .hasMessageEndingWith("is not a draft.");
    }

    @Test
    void acceptsItemsThatDoNotAddUp() {
        final Transaction draft = draft(item("Bread", "-7.50"), item("Milk", "-2.50"));
        payload.setItems(List.of(change(draft.getItems().getFirst().getId(), "-1.00")));

        assertThatCode(() -> DraftTransactionCorrection.validate(draft, payload))
                .doesNotThrowAnyException();
    }

    private static void assertTransaction(final Transaction transaction, final LocalDate date,
            final String amount, final String description) {
        assertThat(transaction.getDate()).isEqualTo(date);
        assertThat(transaction.getAmount()).isEqualByComparingTo(amount);
        assertThat(transaction.getName()).isEqualTo(description);
    }

    private static void assertItem(final Transaction transaction, final int index,
            final String description, final String amount) {
        final TransactionItem item = transaction.getItems().get(index);
        assertThat(item.getDescription()).isEqualTo(description);
        assertThat(item.getAmount()).isEqualByComparingTo(amount);
    }

    private static Transaction draft(final TransactionItem... items) {
        final Transaction transaction = new Transaction();
        transaction.setId(UUID.randomUUID());
        transaction.setDate(DATE);
        transaction.setStatus(TransactionStatus.DRAFT);
        transaction.setAmount(new BigDecimal("-10.00"));
        transaction.setName("Supermarket");
        transaction.setItems(new ArrayList<>(List.of(items)));
        return transaction;
    }

    private static TransactionItem item(final String description, final String amount) {
        final TransactionItem item = new TransactionItem();
        item.setId(UUID.randomUUID());
        item.setDescription(description);
        item.setAmount(new BigDecimal(amount));
        return item;
    }

    private static UpdateDraftTransactionItemDTO change(final UUID id, final String amount) {
        final UpdateDraftTransactionItemDTO change = new UpdateDraftTransactionItemDTO();
        change.setId(id);
        change.setAmount(new BigDecimal(amount));
        return change;
    }
}
