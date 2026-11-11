package com.cycrilabs.vuestra.accounting.core.watchlist.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * Named group that organizes the watchlist; its name is unique regardless of case and its
 * position orders the groups.
 */
@Getter
@Setter
@Entity
@Table(name = "watchlist_groups")
@NamedQuery(name = WatchlistGroup.FIND_ALL,
        query = "SELECT g FROM WatchlistGroup g ORDER BY g.position, g.name")
public class WatchlistGroup extends BaseEntity {
    public static final String FIND_ALL = "WatchlistGroup.findAll";

    @NotBlank
    @Size(max = 100)
    private String name;

    private int position;
}
