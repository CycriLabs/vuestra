package com.cycrilabs.vuestra.acl.ext.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Grant;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;

/**
 * An entry to save in the access control list of an entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GrantDTO {
    @NotNull
    private PrincipalType principalType;
    @NotNull
    private UUID principalId;
    @NotNull
    private Permission permission;

    public Grant toGrant() {
        return new Grant(new Principal(principalType, principalId), permission);
    }
}
