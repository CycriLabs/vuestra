package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.Length;

/**
 * A complete session to store. It replaces the caller's session with the same external ID, except
 * for the links that were added or removed by hand. Blank values of optional fields count as
 * missing.
 */
@Getter
@Setter
public class StoreAgentSessionDTO {
    public static final int MAX_LENGTH = 255;
    public static final int MAX_TITLE_LENGTH = 512;

    /**
     * ID of the session in the tool; identifies the session together with its owner.
     */
    @NotBlank
    @Length(max = MAX_LENGTH)
    private String externalId;
    /**
     * The tool the agent ran in, e.g. {@code Claude Code}.
     */
    @NotBlank
    @Length(max = MAX_LENGTH)
    private String tool;
    @Length(max = MAX_LENGTH)
    private String toolVersion;
    /**
     * The role of the agent, e.g. {@code backend}; missing for a session without one.
     */
    @Length(max = MAX_LENGTH)
    private String agentRole;
    @NotBlank
    @Length(max = MAX_TITLE_LENGTH)
    private String title;
    /**
     * Slug of the Vuestra project the session belongs to; optional.
     */
    @Length(max = MAX_LENGTH)
    private String projectSlug;
    /**
     * The repository the agent worked in, e.g. {@code CycriLabs/vuestra}; missing outside a
     * repository, as is the branch.
     */
    @Length(max = MAX_LENGTH)
    private String repository;
    @Length(max = MAX_LENGTH)
    private String branch;
    @NotNull
    private Instant startTime;
    /**
     * End of the session; missing while it is running.
     */
    private Instant endTime;
    @Length(max = MAX_LENGTH)
    private String model;
    @Valid
    private TokenUsageDTO tokenUsage;
    @NotNull
    private AgentSessionStatus status;
    /**
     * The summary the agent writes at the end: goal, decisions, state and open points of the work,
     * as Markdown. It is not the transcript of the session.
     */
    private String handoffSummary;
    /**
     * External ID of the session that started this one. The parent may be stored later or never.
     */
    @Length(max = MAX_LENGTH)
    private String parentExternalId;
    /**
     * The links the tool knows. They replace those of earlier uploads only: a link that was added
     * by hand stays if it is missing here, and one that was removed by hand stays removed.
     */
    private List<@NotNull @Valid AgentSessionLinkDTO> links = new ArrayList<>();
}
