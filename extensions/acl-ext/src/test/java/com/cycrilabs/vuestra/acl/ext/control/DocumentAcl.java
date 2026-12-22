package com.cycrilabs.vuestra.acl.ext.control;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.acl.ext.entity.AclEntryBase;

/**
 * The ACL entries of {@link Document}.
 */
@Getter
@Setter
@Entity
public class DocumentAcl extends AclEntryBase {
    @ManyToOne(optional = false)
    private Document document;
}
