package com.cycrilabs.vuestra.acl.ext.dto;

import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;

/**
 * A person or organization with its display name, as shown in the access of an entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PrincipalDTO {
    private PrincipalType type;
    private UUID id;
    /**
     * Name of the person or organization; missing if it no longer exists.
     */
    private String name;
    /**
     * Email of the person or organization, if any.
     */
    private String email;
    /**
     * Whether the person or organization no longer exists.
     */
    private boolean unknown;

    /**
     * A principal without its name, which the orchestrator resolves.
     */
    public static PrincipalDTO unresolved(final Principal principal) {
        return new PrincipalDTO(principal.type(), principal.id(), null, null, false);
    }

    /**
     * A principal that no longer exists.
     */
    public static PrincipalDTO unknown(final Principal principal) {
        return new PrincipalDTO(principal.type(), principal.id(), null, null, true);
    }
}
