-- Watchlist: securities the user follows without necessarily holding them.

-- com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry
CREATE TABLE watchlist_entries
(
    -- BaseEntity
    id          UUID NOT NULL,
    creator     VARCHAR(255),
    created     TIMESTAMP(6),
    updated     TIMESTAMP(6),
    -- WatchlistEntry
    security_id UUID NOT NULL,

    CONSTRAINT pk_watchlist_entries PRIMARY KEY (id),
    CONSTRAINT uk_watchlist_entries_security UNIQUE (security_id),
    CONSTRAINT fk_watchlist_entries_security FOREIGN KEY (security_id) REFERENCES securities (id)
);
