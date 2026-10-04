package com.cycrilabs.vuestra.accounting.core.valuations.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.Audited;

import com.cycrilabs.vuestra.accounting.api.valuations.entity.ValuationKind;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;

/**
 * Entry that sets the balance of an account to the absolute {@link Entry#getAmount() amount} at
 * its date, e.g. the opening balance or the estimated value of a property. Valuations change the
 * net worth without being income or expenses.
 */
@Getter
@Setter
@Entity
@Table(name = "valuations")
@PrimaryKeyJoinColumn(foreignKey = @ForeignKey(name = "fk_valuations_entry"))
@NamedQuery(name = Valuation.FIND_BY_ACCOUNT, query = """
        SELECT v FROM Valuation v WHERE v.accountId = :accountId
        ORDER BY v.date DESC, v.created DESC""")
@NamedQuery(name = Valuation.FIND_BY_ACCOUNT_AND_KIND, query = """
        SELECT v FROM Valuation v WHERE v.accountId = :accountId AND v.kind = :kind
        ORDER BY v.date, v.created""")
@Audited
public class Valuation extends Entry {
    public static final String FIND_BY_ACCOUNT = "Valuation.findByAccount";
    public static final String FIND_BY_ACCOUNT_AND_KIND = "Valuation.findByAccountAndKind";

    @NotNull
    @Enumerated(EnumType.STRING)
    private ValuationKind kind;
}
