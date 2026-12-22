package com.cycrilabs.vuestra.acl.ext.dto;

import java.util.Collection;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;
import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Principal;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

/**
 * The access of an entity: owner, visibility, entries and the permission of the current user.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccessDTO {
    /**
     * The owner; missing for entities without owner.
     */
    private PrincipalDTO owner;
    private Visibility visibility;
    private List<AclEntryDTO> entries;
    /**
     * The effective permission of the current user.
     */
    private Permission myPermission;

    /**
     * The access of the entity; names of the principals are not resolved yet.
     *
     * @param permission
     *         the effective permission of the current user, {@code null} if there is none
     */
    public static AccessDTO of(final AccessControlled entity,
            final Collection<? extends AclEntryBase> entries, final Permission permission) {
        final Principal owner =
                entity.getOwnership() == null ? null : entity.getOwnership().owner();
        return new AccessDTO(owner == null ? null : PrincipalDTO.unresolved(owner),
                entity.getVisibility(),
                entries.stream()
                        .map(entry -> new AclEntryDTO(PrincipalDTO.unresolved(entry.principal()),
                                entry.getPermission()))
                        .toList(),
                permission);
    }
}
