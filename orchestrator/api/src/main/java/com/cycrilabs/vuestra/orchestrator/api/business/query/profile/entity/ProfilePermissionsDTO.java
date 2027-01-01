package com.cycrilabs.vuestra.orchestrator.api.business.query.profile.entity;

import java.util.ArrayList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * The permissions the current user holds through their roles.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProfilePermissionsDTO {
    /**
     * Permission keys, sorted.
     */
    private List<String> permissions = new ArrayList<>();
    /**
     * What the token of the request is limited to, e.g. {@code agent-session-upload}. Left out if
     * the token is not limited.
     */
    private String limitedTo;
}
