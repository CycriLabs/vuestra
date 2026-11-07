package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import jakarta.ws.rs.core.Response;

/**
 * Responses with iCalendar content.
 */
final class CalendarResponses {
    static final String MEDIA_TYPE = "text/calendar; charset=UTF-8";

    private CalendarResponses() {
    }

    /**
     * The calendar as file to download.
     */
    static Response attachment(final String calendar, final String fileName) {
        return Response.ok(calendar, MEDIA_TYPE)
                .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                .build();
    }
}
