package com.cycrilabs.vuestra.batch.processing.api.jobs.entity;

/**
 * Names and parameters of the jobs of the batch catalog, for the modules that start them, e.g.
 * the orchestrator for the manual synchronizations. The jobs are part of batch-processing and call
 * the services of the domains; the domains know nothing of them.
 */
public final class CatalogJobs {
    private CatalogJobs() {
    }

    public static final class SecurityPriceSync {
        public static final String JOB_NAME = "security-price-sync";
        /**
         * Comma-separated ids of the securities to synchronize; by default the watched ones.
         */
        public static final String SECURITY_IDS = "securityIds";

        private SecurityPriceSync() {
        }
    }

    public static final class ExchangeRateSync {
        public static final String JOB_NAME = "exchange-rate-sync";
        public static final String START_DATE = "startDate";
        public static final String END_DATE = "endDate";

        private ExchangeRateSync() {
        }
    }

    public static final class DividendSync {
        public static final String JOB_NAME = "dividend-sync";
        public static final String FORCE = "force";

        private DividendSync() {
        }
    }

    public static final class EarningsSync {
        public static final String JOB_NAME = "earnings-sync";
        public static final String FORCE = "force";

        private EarningsSync() {
        }
    }

    public static final class NoteExpiry {
        public static final String JOB_NAME = "note-expiry";

        private NoteExpiry() {
        }
    }

    public static final class DeskBookingReminders {
        public static final String JOB_NAME = "desk-booking-reminders";

        private DeskBookingReminders() {
        }
    }
}
