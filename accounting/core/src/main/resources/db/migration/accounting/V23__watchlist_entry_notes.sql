-- Notes on watchlist entries: an optional free text per watched security, e.g. why it is
-- watched, with the time it was last changed. Removing the entry removes its note.

-- com.cycrilabs.vuestra.accounting.core.watchlist.entity.WatchlistEntry
ALTER TABLE watchlist_entries
    ADD COLUMN notes         VARCHAR(2000),
    ADD COLUMN notes_updated TIMESTAMP(6);
