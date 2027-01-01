package com.cycrilabs.vuestra.mcp.core.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.agentsessions.api.sessions.entity.InvalidAgentSessionException;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.NoSuchEntityException;

class ToolErrorsTest {
    private static WebApplicationException processError(final Object data) {
        final ProcessErrorResponseDTO error = new ProcessErrorResponseDTO();
        error.setData(data);
        return new WebApplicationException(
                Response.status(Response.Status.BAD_REQUEST).entity(error).build());
    }

    @Test
    void describesMissingEntities() {
        assertThat(ToolErrors.describe(new DataNotFoundException("Project", "vuestra")))
                .contains("Entity of type \"Project\" with key \"vuestra\" not found");
    }

    @Test
    void describesEntitiesTheUserMayNotRead() {
        assertThat(ToolErrors.describe(new NoSuchEntityException("Issue \"1\" not found.")))
                .contains("Issue \"1\" not found.");
    }

    @Test
    void describesInvalidQueriesForSessions() {
        assertThat(ToolErrors.describe(
                new InvalidAgentSessionException("link", "\"x\" is not the URL of an issue.")))
                .contains("\"x\" is not the URL of an issue.");
    }

    @Test
    void describesProcessErrors() {
        assertThat(ToolErrors.describe(processError(
                new ProcessErrorDTO("VALIDATION_ERROR", "Title must not be blank", null))))
                .contains("Title must not be blank");
    }

    @Test
    void addsTheDetailsOfProcessErrors() {
        assertThat(ToolErrors.describe(processError(
                Map.of("message", "Invalid issue", "details", "title: must not be blank"))))
                .contains("Invalid issue (title: must not be blank)");
    }

    @Test
    void fallsBackToTheReasonOfClientErrors() {
        assertThat(ToolErrors.describe(new WebApplicationException(Response.Status.CONFLICT)))
                .contains("Conflict");
    }

    @Test
    void usesTheMessageOfClientErrors() {
        assertThat(ToolErrors.describe(new BadRequestException("Project has no workflow")))
                .contains("Project has no workflow");
    }

    @Test
    void leavesServerErrorsAndOtherFailuresAlone() {
        assertThat(ToolErrors.describe(
                new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR))).isEmpty();
        assertThat(ToolErrors.describe(new IllegalStateException("boom"))).isEmpty();
    }
}
