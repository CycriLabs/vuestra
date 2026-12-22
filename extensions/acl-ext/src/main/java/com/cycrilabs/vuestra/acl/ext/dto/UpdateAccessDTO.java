package com.cycrilabs.vuestra.acl.ext.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.Visibility;

/**
 * The visibility and the complete access control list to save for an entity.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAccessDTO {
    @NotNull
    private Visibility visibility;
    @NotNull
    private List<@NotNull @Valid GrantDTO> entries;
}
