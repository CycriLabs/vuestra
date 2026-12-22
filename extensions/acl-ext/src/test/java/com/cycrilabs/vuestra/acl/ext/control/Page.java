package com.cycrilabs.vuestra.acl.ext.control;

import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jpa.ext.entity.BaseEntity;

/**
 * A part of {@link Document} without access control of its own, for the tests.
 */
@Getter
@Setter
@Entity
public class Page extends BaseEntity {
    @ManyToOne(optional = false)
    private Document document;
}
