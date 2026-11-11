package com.cycrilabs.vuestra.accounting.api.watchlist.entity;

/**
 * Exception thrown when an operation on watchlist groups violates a domain rule.
 */
public class InvalidWatchlistGroupException extends RuntimeException {
    public InvalidWatchlistGroupException(final String message) {
        super(message);
    }
}
