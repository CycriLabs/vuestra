package com.cycrilabs.vuestra.accounting.core.watchlist.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Watched security; a security is watched at most once.
 */
@Getter
@Setter
@Entity
@Table(name = "watchlist_entries", uniqueConstraints = @UniqueConstraint(
        name = "uk_watchlist_entries_security", columnNames = "security_id"))
@NamedQuery(name = WatchlistEntry.FIND_ALL, query = """
        SELECT w FROM WatchlistEntry w JOIN FETCH w.security s ORDER BY s.ticker""")
@NamedQuery(name = WatchlistEntry.FIND_BY_SECURITY,
        query = "SELECT w FROM WatchlistEntry w WHERE w.security.id = :securityId")
@NamedQuery(name = WatchlistEntry.DELETE_BY_SECURITY,
        query = "DELETE FROM WatchlistEntry w WHERE w.security = :security")
public class WatchlistEntry extends BaseEntity {
    public static final String FIND_ALL = "WatchlistEntry.findAll";
    public static final String FIND_BY_SECURITY = "WatchlistEntry.findBySecurity";
    public static final String DELETE_BY_SECURITY = "WatchlistEntry.deleteBySecurity";

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "security_id",
            foreignKey = @ForeignKey(name = "fk_watchlist_entries_security"))
    private Security security;
}
