package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.timelogs.boundary;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.CreateTimeLogDTO;
import com.cycrilabs.vuestra.timelogs.api.logs.entity.TimeLogDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface TimeLogsCommandResource {
    /**
     * Create a new time log entry.
     *
     * @param request the time log creation request
     * @return the created time log
     */
    @POST
    ProcessResponseDTO<TimeLogDTO> createTimeLog(
            @NotNull @Valid ProcessRequestDTO<CreateTimeLogDTO> request);
}
