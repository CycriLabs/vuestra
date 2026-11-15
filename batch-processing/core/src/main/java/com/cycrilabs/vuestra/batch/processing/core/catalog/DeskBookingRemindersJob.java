package com.cycrilabs.vuestra.batch.processing.core.catalog;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.CatalogJobs.DeskBookingReminders;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJob;
import com.cycrilabs.vuestra.batch.processing.core.jobs.control.BatchJobContext;
import com.cycrilabs.vuestra.batch.processing.core.jobs.entity.BatchJobDefinition;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary.DeskBookingRemindersService;
import com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.entity.DeskBookingRemindersDTO;

/**
 * Reminds the bookers of the desks booked for tomorrow through the desk-booking reminders of the
 * orchestrator; each booking is reminded once, also if the job runs several times a day.
 */
@RequiredArgsConstructor
@ApplicationScoped
public class DeskBookingRemindersJob implements BatchJob {
    static final String DEFAULT_CRON = "0 0 17 * * ?";

    private final DeskBookingRemindersService service;
    private final CatalogJobSchedules schedules;

    @Override
    public BatchJobDefinition definition() {
        return BatchJobDefinition.builder()
                .jobName(DeskBookingReminders.JOB_NAME)
                .displayName("Desk booking reminders")
                .description("Notifies the bookers of the desks booked for tomorrow.")
                .defaultSchedule(schedules.defaultSchedule(
                        DeskBookingReminders.JOB_NAME, DEFAULT_CRON, "Europe/Berlin"))
                .build();
    }

    @Override
    public void execute(final BatchJobContext context) {
        final DeskBookingRemindersDTO result = service.remind();
        context.addFetched(result.getBookings());
        context.addProcessed(result.getReminded());
        for (final DeskBookingRemindersDTO.Failure failure : result.getFailures()) {
            context.addFailed("desk booking " + failure.getBookingId(), failure.getMessage());
        }
    }
}
