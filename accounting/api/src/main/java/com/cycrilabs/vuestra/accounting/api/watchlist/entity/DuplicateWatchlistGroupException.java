package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

/**
 * Exception thrown when a watchlist group would get the name of another group.
 */
public class DuplicateWatchlistGroupException extends RuntimeException {
    public DuplicateWatchlistGroupException(final String message) {
        super(message);
    }
}
