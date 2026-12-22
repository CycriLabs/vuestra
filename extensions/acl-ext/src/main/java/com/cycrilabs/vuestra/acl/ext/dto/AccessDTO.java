package com.cycrilabs.vuestra.acl.ext.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

/**
 * The access of an entity: owner, visibility, entries and the permission of the current user.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AccessDTO {
    private PrincipalDTO owner;
    private Visibility visibility;
    private List<AclEntryDTO> entries;
    /**
     * The effective permission of the current user.
     */
    private Permission myPermission;
}
