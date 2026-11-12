package com.cycrilabs.vuestra.accounting.core.sync.control;

import java.util.Optional;

/**
 * Lets one run of a synchronization happen at a time. A manual start reserves its run before it
 * starts the batch job that executes it, so that the run is reported as running at once; the
 * batch job then takes the reserved run over.
 *
 * @param <R> the type of the runs
 */
public final class SyncRunGate<R> {
    /**
     * The reserved or running run, {@code null} if there is none.
     */
    private R run;
    private boolean reserved;

    public synchronized boolean isRunning() {
        return run != null;
    }

    /**
     * Lets a run in that is executed at once.
     *
     * @return {@code false} if another run is reserved or running
     */
    public synchronized boolean tryEnter(final R candidate) {
        if (run != null) {
            return false;
        }
        run = candidate;
        reserved = false;
        return true;
    }

    /**
     * Reserves a run that a batch job executes later.
     *
     * @return {@code false} if another run is reserved or running
     */
    public synchronized boolean tryReserve(final R candidate) {
        if (!tryEnter(candidate)) {
            return false;
        }
        reserved = true;
        return true;
    }

    /**
     * Takes over the reserved run to execute it.
     *
     * @return the reserved run; empty if there is none
     */
    public synchronized Optional<R> takeReserved() {
        if (!reserved) {
            return Optional.empty();
        }
        reserved = false;
        return Optional.of(run);
    }

    /**
     * Ends a run that was let in or taken over.
     */
    public synchronized void exit(final R finished) {
        if (run == finished) {
            run = null;
            reserved = false;
        }
    }
}
