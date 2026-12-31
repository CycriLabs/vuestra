package com.cycrilabs.vuestra.agentsessions.api.sessions.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.service.api.common.BaseDTO;

/**
 * A stored session; see {@link StoreAgentSessionDTO} for its metadata.
 */
@Getter
@Setter
public class AgentSessionDTO extends BaseDTO {
    private UUID id;
    private String externalId;
    private String tool;
    private String toolVersion;
    private String agentRole;
    private String title;
    private String projectSlug;
    private String repository;
    private String branch;
    private Instant startTime;
    private Instant endTime;
    private String model;
    private TokenUsageDTO tokenUsage;
    private AgentSessionStatus status;
    private String handoffSummary;
    private String parentExternalId;
    /**
     * The stored session of the same owner that {@link #parentExternalId} names. Only set when a
     * single session is read, and only if the current user may read the parent.
     */
    private UUID parentId;
    private List<AgentSessionLinkDTO> links = new ArrayList<>();
    private PrincipalType ownerType;
    private UUID ownerId;
    private Visibility visibility;
    /**
     * The effective permission of the current user on the session.
     */
    private Permission myPermission;
}
