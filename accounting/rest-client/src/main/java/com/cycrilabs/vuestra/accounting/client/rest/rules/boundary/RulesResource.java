package com.cycrilabs.vuestra.accounting.client.rest.rules.boundary;

import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.accounting.api.rules.entity.ApplyRuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleApplicationResultDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.RuleDTO;
import com.cycrilabs.vuestra.accounting.api.rules.entity.SaveRuleDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public interface RulesResource {
    @POST
    RuleDTO create(@NotNull @Valid final SaveRuleDTO payload);

    @PUT
    @Path("{id}")
    RuleDTO update(@PathParam("id") final UUID id, @NotNull @Valid final SaveRuleDTO payload);

    @DELETE
    @Path("{id}")
    Response delete(@PathParam("id") final UUID id);

    @GET
    ListDTO<RuleDTO> read();

    @GET
    @Path("{id}")
    RuleDTO read(@PathParam("id") final UUID id);

    @POST
    @Path("{id}/apply")
    RuleApplicationResultDTO apply(@PathParam("id") final UUID id, final ApplyRuleDTO payload);
}
