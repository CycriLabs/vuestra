package com.cycrilabs.vuestra.accounting.core.entries.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Index;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.hibernate.envers.RelationTargetAuditMode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.api.shared.entity.MoneyDirection;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionStatus;
import com.cycrilabs.vuestra.accounting.core.accounts.entity.Account;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Generic ledger record of an account. Every change of an account's balance is an entry; the
 * business meaning is defined by the concrete subtype (e.g. a transaction or a valuation), which
 * shares the primary key with the entry.
 * <p>
 * The sign of the {@link #amount} follows the convention documented in {@link MoneyDirection}.
 */
@Getter
@Setter
@Entity
@Table(name = "entries", indexes = {
        @Index(name = "idx_entries_account_id_date",
                columnList = Entry.COLUMN_ACCOUNT_ID + ", " + Entry_.DATE)
})
@Inheritance(strategy = InheritanceType.JOINED)
@NamedQuery(name = Entry.FIND_FINAL_BY_ACCOUNT, query = """
        SELECT e FROM Entry e
        WHERE e.accountId = :accountId AND e.status = :status AND e.date >= :from
        ORDER BY e.date, e.time NULLS FIRST, e.created""")
@Audited
@NamedQuery(name = Entry.FIND_EARLIEST_DATE, query = """
        SELECT MIN(e.date) FROM Entry e
        WHERE e.accountId = :accountId AND e.status = :status AND e.id <> :excludedId""")
@NamedQuery(name = Entry.FIND_EARLIEST_FINAL_DATE,
        query = "SELECT MIN(e.date) FROM Entry e WHERE e.status = :status")
@NamedQuery(name = Entry.FIND_EARLIEST_FINAL_DATE_OF_ACCOUNTS, query = """
        SELECT MIN(e.date) FROM Entry e
        WHERE e.accountId IN :accountIds AND e.status = :status""")
public abstract class Entry extends BaseEntity {
    public static final String FIND_EARLIEST_FINAL_DATE_OF_ACCOUNTS =
            "Entry.findEarliestFinalDateOfAccounts";
    public static final String FIND_EARLIEST_FINAL_DATE = "Entry.findEarliestFinalDate";
    public static final String FIND_FINAL_BY_ACCOUNT = "Entry.findFinalByAccount";
    public static final String FIND_EARLIEST_DATE = "Entry.findEarliestDate";

    public static final String COLUMN_ACCOUNT_ID = "account_id";

    @NotNull
    @NotAudited
    @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = COLUMN_ACCOUNT_ID, updatable = false,
            foreignKey = @ForeignKey(name = "fk_entries_account"))
    private Account account;
    @NotAudited
    @Column(name = COLUMN_ACCOUNT_ID, insertable = false, updatable = false)
    private UUID accountId;
    /**
     * Booking date; balances are calculated per day.
     */
    @NotNull
    private LocalDate date;
    /**
     * Optional time of day, e.g. from a receipt.
     */
    private LocalTime time;
    @NotNull
    @Column(precision = 19, scale = 4)
    private BigDecimal amount;
    /**
     * ISO 4217 currency code of the {@link #amount}.
     */
    @NotNull
    @Column(length = 3)
    private String currency;
    @NotNull
    private String name;
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String notes;
    /**
     * Excluded entries still count for the account balance, but are ignored in reports and
     * budgets.
     */
    private boolean excluded;
    @NotNull
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    /**
     * Identifier of the entry in an external system (import or bank sync), used to detect
     * duplicates.
     */
    private String externalId;
    /**
     * Import that created this entry, if any.
     */
    private UUID importId;
    /**
     * Attributes the user changed manually; rules never overwrite them.
     */
    @NotAudited
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "varchar(255)[]")
    private Set<String> lockedAttributes = new HashSet<>();

    /**
     * Returns {@link #date} and {@link #time} combined; a missing time is treated as the start
     * of the day.
     */
    public LocalDateTime getIssueDate() {
        if (date == null) {
            return null;
        }
        return date.atTime(time == null ? LocalTime.MIDNIGHT : time);
    }

    /**
     * Sets {@link #date} and {@link #time} from the given timestamp.
     */
    public void setIssueDate(final LocalDateTime issueDate) {
        date = issueDate == null ? null : issueDate.toLocalDate();
        time = issueDate == null ? null : issueDate.toLocalTime();
    }
}
