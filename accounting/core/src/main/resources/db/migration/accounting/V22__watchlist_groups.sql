-- Watchlist groups: named groups that organize the single watchlist, e.g. "Dividend stocks". A
-- watched security belongs to any number of groups or to none.

-- com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistGroup
CREATE TABLE watchlist_groups
(
    -- BaseEntity
    id       UUID         NOT NULL,
    creator  VARCHAR(255),
    created  TIMESTAMP(6),
    updated  TIMESTAMP(6),
    -- WatchlistGroup
    name     VARCHAR(100) NOT NULL,
    position INTEGER      NOT NULL,

    CONSTRAINT pk_watchlist_groups PRIMARY KEY (id)
);

-- names are unique regardless of case
CREATE UNIQUE INDEX uk_watchlist_groups_name ON watchlist_groups (LOWER(name));

-- groups of the watchlist entries; the cascades are required since watchlist entries are also
-- deleted by a bulk query when their security is deleted, which skips JPA cascades
CREATE TABLE watchlist_entry_groups
(
    entry_id UUID NOT NULL,
    group_id UUID NOT NULL,

    CONSTRAINT pk_watchlist_entry_groups PRIMARY KEY (entry_id, group_id),
    CONSTRAINT fk_watchlist_entry_groups_entry FOREIGN KEY (entry_id)
        REFERENCES watchlist_entries (id) ON DELETE CASCADE,
    CONSTRAINT fk_watchlist_entry_groups_group FOREIGN KEY (group_id)
        REFERENCES watchlist_groups (id) ON DELETE CASCADE
);

CREATE INDEX idx_watchlist_entry_groups_group ON watchlist_entry_groups (group_id);
