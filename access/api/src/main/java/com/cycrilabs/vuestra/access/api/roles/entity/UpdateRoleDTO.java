package com.cycrilabs.vuestra.access.api.roles.entity;

import java.util.HashSet;
import java.util.Set;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Changes of a role. System roles keep their name; permissions are ignored for a role with all
 * permissions.
 */
@Getter
@Setter
@NoArgsConstructor
public class UpdateRoleDTO {
    public static final int MAX_NAME_LENGTH = 255;
    public static final int MAX_DESCRIPTION_LENGTH = 1024;

    @NotBlank
    @Size(max = MAX_NAME_LENGTH)
    private String name;
    @Size(max = MAX_DESCRIPTION_LENGTH)
    private String description;
    /**
     * Permission keys of the catalog.
     */
    @NotNull
    private Set<String> permissions = new HashSet<>();
}
