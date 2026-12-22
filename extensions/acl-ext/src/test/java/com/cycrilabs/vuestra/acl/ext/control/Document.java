package com.cycrilabs.vuestra.acl.ext.control;

import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.AccessControlled;
import com.cycrilabs.vuestra.acl.ext.entity.Ownership;
import com.cycrilabs.vuestra.acl.ext.entity.Visibility;
import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * An access controlled entity for the tests.
 */
@Getter
@Setter
@Entity
public class Document extends BaseEntity implements AccessControlled {
    @Embedded
    private Ownership ownership;
    @Enumerated(EnumType.STRING)
    private Visibility visibility;
}
