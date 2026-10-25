package com.cycrilabs.vuestra.accounting.core.dividends.entity;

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
 * Outcome of the dividend synchronization of a security; a security has at most one state, which
 * is created by its first synchronization.
 */
@Getter
@Setter
@Entity
@Table(name = "dividend_sync_states", uniqueConstraints = @UniqueConstraint(
        name = "uk_dividend_sync_states_security", columnNames = "security_id"))
@NamedQuery(name = DividendSyncState.FIND_BY_SECURITIES, query = """
        SELECT s FROM DividendSyncState s WHERE s.security.id IN :securityIds""")
@NamedQuery(name = DividendSyncState.FIND_LAST_SUCCESS,
        query = "SELECT MAX(s.lastSuccessAt) FROM DividendSyncState s")
@NamedQuery(name = DividendSyncState.DELETE_BY_SECURITY,
        query = "DELETE FROM DividendSyncState s WHERE s.security = :security")
public class DividendSyncState extends BaseEntity {
    public static final String FIND_BY_SECURITIES = "DividendSyncState.findBySecurities";
    public static final String FIND_LAST_SUCCESS = "DividendSyncState.findLastSuccess";
    public static final String DELETE_BY_SECURITY = "DividendSyncState.deleteBySecurity";

    @NotNull
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_dividend_sync_states_security"))
    private Security security;
    /**
     * Time the synchronization last tried to read the dividends.
     */
    @NotNull
    private Instant lastAttemptAt;
    /**
     * Time the synchronization last read and stored the dividends; {@code null} if never.
     */
    private Instant lastSuccessAt;
    /**
     * Reason the last attempt failed; {@code null} if it succeeded.
     */
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    private String lastError;
}
