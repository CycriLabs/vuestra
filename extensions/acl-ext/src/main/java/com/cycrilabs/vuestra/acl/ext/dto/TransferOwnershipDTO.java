package com.cycrilabs.vuestra.acl.ext.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.PrincipalType;

/**
 * The new owner of an entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferOwnershipDTO {
    @NotNull
    private PrincipalType ownerType;
    @NotNull
    private UUID ownerId;

    public Principal toPrincipal() {
        return new Principal(ownerType, ownerId);
    }
}
