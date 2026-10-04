package com.cycrilabs.vuestra.orchestrator.client.rest.business.command.accounting.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.EmptyDataDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface RulesCommandResource {
    @POST
    ProcessResponseDTO<RuleDTO> create(
            @NotNull @Valid final ProcessRequestDTO<SaveRuleDTO> payload);

    /**
     * Replaces the rule with all its conditions and actions.
     */
    @PUT
    @Path("{id}")
    ProcessResponseDTO<RuleDTO> update(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<SaveRuleDTO> payload);

    @POST
    @Path("{id}/delete")
    ProcessResponseDTO<Void> delete(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<EmptyDataDTO> payload);

    /**
     * Applies the rule to the existing transactions; with {@code dryRun} only counts them.
     */
    @POST
    @Path("{id}/apply")
    ProcessResponseDTO<RuleApplicationResultDTO> apply(@PathParam("id") final UUID id,
            @NotNull @Valid final ProcessRequestDTO<ApplyRuleDTO> payload);
}
