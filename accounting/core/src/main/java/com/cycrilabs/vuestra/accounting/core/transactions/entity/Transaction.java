package com.cycrilabs.vuestra.accounting.core.transactions.entity;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionKind;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;

/**
 * Entry that represents a cash flow of an account, e.g. a purchase or a salary payment.
 */
@Getter
@Setter
@Entity
@Table(name = "transactions")
@PrimaryKeyJoinColumn(foreignKey = @ForeignKey(name = "fk_transactions_entry"))
@NamedQuery(name = Transaction.FIND_BY_STATUS_IN_PERIOD, query = """
        SELECT DISTINCT t FROM Transaction t LEFT JOIN FETCH t.items
        WHERE t.accountId IN :accountIds AND t.status = :status
            AND t.date >= :start AND t.date <= :end""")
@Audited
public class Transaction extends Entry {
    public static final String FIND_BY_STATUS_IN_PERIOD = "Transaction.findByStatusInPeriod";
    public static final String COLUMN_CATEGORY_ID = "category_id";
    public static final String COLUMN_MERCHANT_ID = "merchant_id";

    @NotNull
    @Enumerated(EnumType.STRING)
    private TransactionKind kind;
    @NotEmpty
    @OneToMany(fetch = FetchType.LAZY,
            mappedBy = "transaction",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<TransactionItem> items;
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_CATEGORY_ID, foreignKey = @ForeignKey(name = "fk_category"))
    private Category category;
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_MERCHANT_ID, foreignKey = @ForeignKey(name = "fk_merchant"))
    private Merchant merchant;

    /**
     * Moves the items that had the previous category of the transaction to its current one, as
     * reports use the item categories. Items of a split with other categories keep theirs.
     *
     * @param previous the category of the transaction before it was changed
     */
    public void moveItemsFromCategory(final Category previous) {
        final UUID previousId = previous == null ? null : previous.getId();
        if (Objects.equals(previousId, category == null ? null : category.getId())) {
            return;
        }
        items.stream()
                .filter(item -> item.getCategory() != null
                        && item.getCategory().getId().equals(previousId))
                .forEach(item -> item.setCategory(category));
    }
}
