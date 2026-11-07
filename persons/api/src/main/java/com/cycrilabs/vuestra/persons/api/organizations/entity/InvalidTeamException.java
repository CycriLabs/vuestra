package com.cycrilabs.vuestra.persons.api.organizations.entity;

import java.util.List;

import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

import lombok.Getter;

/**
 * Exception thrown when a change of a team violates a rule. The details carry an error code per
 * violation, e.g. {@code TEAM_NAME_DUPLICATE}.
 */
@Getter
public class InvalidTeamException extends RuntimeException {
    public static final String TEAM_NAME_DUPLICATE = "TEAM_NAME_DUPLICATE";
    public static final String TEAM_MEMBER_NOT_EMPLOYED = "TEAM_MEMBER_NOT_EMPLOYED";
    public static final String TEAM_IN_USE = "TEAM_IN_USE";

    private final List<APIErrorDetailDTO> details;

    public InvalidTeamException(final List<APIErrorDetailDTO> details) {
        super(details.stream().map(APIErrorDetailDTO::getDetail).reduce((a, b) -> a + " " + b)
                .orElse("Invalid team."));
        this.details = List.copyOf(details);
    }

    public InvalidTeamException(final String errorCode, final String source,
            final String detail, final Object value) {
        this(List.of(APIErrorDetailDTO.builder().errorCode(errorCode).source(source)
                .detail(detail).value(value).build()));
    }
}
