package com.cycrilabs.vuestra.orchestrator.core.business.command.organizations.tasks;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidTeamException;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

class OrganizationTaskErrorsTest {
    @Test
    void returnsTheResult() {
        assertThat(OrganizationTaskErrors.reportAsValidationError(() -> "team")).isEqualTo("team");
    }

    @Test
    void reportsInvalidTeamsWithTheirDetails() {
        final List<APIErrorDetailDTO> details = List.of(
                detail(InvalidTeamException.TEAM_IN_USE, "floorPlans[1]", "HQ"),
                detail(InvalidTeamException.TEAM_IN_USE, "desks[2]", "HQ / 12"));

        assertThatThrownBy(() -> OrganizationTaskErrors.reportAsValidationError(() -> {
            throw new InvalidTeamException(details);
        }))
                .isInstanceOfSatisfying(ProcessValidationError.class, error -> assertThat(
                        error.getDetails()).isEqualTo(details));
    }

    @Test
    void reportsUnknownTeamsAsValidationError() {
        assertThatThrownBy(() -> OrganizationTaskErrors.reportAsValidationError(() -> {
            throw new DataNotFoundException("Team not found.");
        }))
                .isInstanceOf(ProcessValidationError.class)
                .hasMessage("Team not found.");
    }

    @Test
    void passesDeniedAccessOn() {
        assertThatThrownBy(() -> OrganizationTaskErrors.reportAsValidationError(() -> {
            throw new OrganizationAccessDeniedException("Admins only.");
        }))
                .isInstanceOf(OrganizationAccessDeniedException.class);
    }

    private static APIErrorDetailDTO detail(final String errorCode, final String source,
            final String value) {
        return APIErrorDetailDTO.builder()
                .errorCode(errorCode)
                .source(source)
                .detail("Team \"Ops\" restricts \"" + value + "\".")
                .value(value)
                .build();
    }
}
