package com.cycrilabs.vuestra.acl.ext.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Permission;

/**
 * An entry of the access control list of an entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AclEntryDTO {
    private PrincipalDTO principal;
    private Permission permission;
}
