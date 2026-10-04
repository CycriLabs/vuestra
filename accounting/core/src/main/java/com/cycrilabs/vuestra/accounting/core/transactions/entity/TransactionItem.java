package com.cycrilabs.vuestra.accounting.core.transactions.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;

import com.cycrilabs.vuestra.accounting.core.categories.entity.Category;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

@Getter
@Setter
@Entity
@Table(name = "transactionItems")
@Audited
public class TransactionItem extends BaseEntity {
    public static final String COLUMN_TRANSACTION_ID = "transaction_id";
    public static final String COLUMN_CATEGORY_ID = "category_id";

    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal amount;
    private String description;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_TRANSACTION_ID, foreignKey = @ForeignKey(name = "fk_transaction"))
    private Transaction transaction;
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_CATEGORY_ID, foreignKey = @ForeignKey(name = "fk_category"))
    private Category category;
}
