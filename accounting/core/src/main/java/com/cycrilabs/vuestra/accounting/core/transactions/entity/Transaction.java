package com.cycrilabs.vuestra.accounting.core.transactions.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionType;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.accounting.core.merchants.entity.Merchant;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "transactions", indexes = {
        @Index(name = "idx_issue_data", columnList = Transaction_.ISSUE_DATE)
})
public class Transaction extends BaseEntity {
    public static final String COLUMN_ACCOUNT_ID = "account_id";
    public static final String COLUMN_CATEGORY_ID = "category_id";
    public static final String COLUMN_MERCHANT_ID = "merchant_id";

    @NotNull
    @Enumerated(EnumType.STRING)
    private TransactionType type;
    @NotNull
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @NotNull
    private BigDecimal amount;
    @NotNull
    private LocalDateTime issueDate;
    @NotNull
    private String description;
    @NotEmpty
    @OneToMany(fetch = FetchType.LAZY,
            mappedBy = "transaction",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<TransactionItem> items;
    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ACCOUNT_ID, foreignKey = @ForeignKey(name = "fk_account"))
    private Account account;
    @Column(name = COLUMN_ACCOUNT_ID, insertable = false, updatable = false)
    private UUID accountId;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_CATEGORY_ID, foreignKey = @ForeignKey(name = "fk_category"))
    private Category category;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_MERCHANT_ID, foreignKey = @ForeignKey(name = "fk_merchant"))
    private Merchant merchant;
}
