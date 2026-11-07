package com.cycrilabs.vuestra.orchestrator.api.business.command.floorplans.boundary;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.CalendarFeedDTO;

public interface CalendarFeedCommandService {
    /**
     * Creates the calendar feed of the current person, or replaces its token.
     *
     * @return the feed with its token, which is only returned here
     */
    ProcessResponseDTO<CalendarFeedDTO> regenerate();

    /**
     * Deletes the calendar feed of the current person.
     */
    void revoke();
}
