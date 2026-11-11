package com.cycrilabs.vuestra.accounting.core.watchlist.entity;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.accounting.api.watchlist.entity.WatchlistEntryDTO;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Security;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Watched security; a security is watched at most once and belongs to any number of groups.
 */
@Getter
@Setter
@Entity
@Table(name = "watchlist_entries", uniqueConstraints = @UniqueConstraint(
        name = "uk_watchlist_entries_security", columnNames = "security_id"))
@NamedQuery(name = WatchlistEntry.FIND_ALL, query = """
        SELECT w FROM WatchlistEntry w JOIN FETCH w.security s LEFT JOIN FETCH w.groups
        ORDER BY s.ticker""")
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

    /**
     * Groups of the entry; the rows of the join table are removed by Hibernate when the entry is
     * removed, and by the database (ON DELETE CASCADE) on bulk deletes and group deletion.
     */
    @ManyToMany
    @JoinTable(name = "watchlist_entry_groups",
            joinColumns = @JoinColumn(name = "entry_id",
                    foreignKey = @ForeignKey(name = "fk_watchlist_entry_groups_entry")),
            inverseJoinColumns = @JoinColumn(name = "group_id",
                    foreignKey = @ForeignKey(name = "fk_watchlist_entry_groups_group")))
    private Set<WatchlistGroup> groups = new HashSet<>();

    /**
     * Free-text note, e.g. why the security is watched; {@code null} if none.
     */
    @Size(max = WatchlistEntryDTO.NOTES_MAX_LENGTH)
    private String notes;

    /**
     * Time the note was last changed; {@code null} if there is no note.
     */
    private LocalDateTime notesUpdated;
}
