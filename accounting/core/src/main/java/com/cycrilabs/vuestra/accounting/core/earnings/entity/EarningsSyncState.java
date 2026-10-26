package com.cycrilabs.vuestra.accounting.core.earnings.entity;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Outcome of the earnings synchronization of a security; a security has at most one state, which
 * is created by its first synchronization.
 */
@Getter
@Setter
@Entity
@Table(name = "earnings_sync_states", uniqueConstraints = @UniqueConstraint(
        name = "uk_earnings_sync_states_security", columnNames = "security_id"))
@NamedQuery(name = EarningsSyncState.FIND_BY_SECURITIES, query = """
        SELECT s FROM EarningsSyncState s WHERE s.security.id IN :securityIds""")
@NamedQuery(name = EarningsSyncState.FIND_LAST_SUCCESS,
        query = "SELECT MAX(s.lastSuccessAt) FROM EarningsSyncState s")
@NamedQuery(name = EarningsSyncState.DELETE_BY_SECURITY,
        query = "DELETE FROM EarningsSyncState s WHERE s.security = :security")
public class EarningsSyncState extends BaseEntity {
    public static final String FIND_BY_SECURITIES = "EarningsSyncState.findBySecurities";
    public static final String FIND_LAST_SUCCESS = "EarningsSyncState.findLastSuccess";
    public static final String DELETE_BY_SECURITY = "EarningsSyncState.deleteBySecurity";

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_earnings_sync_states_security"))
    private Security security;
    /**
     * Time the synchronization last tried to read the earnings.
     */
    @NotNull
    private Instant lastAttemptAt;
    /**
     * Time the synchronization last read and stored the earnings; {@code null} if never.
     */
    private Instant lastSuccessAt;
    /**
     * Reason the last attempt failed; {@code null} if it succeeded.
     */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String lastError;
}
