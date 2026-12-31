package com.cycrilabs.vuestra.agentsessions.core.audit.entity;

import jakarta.persistence.Entity;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.envers.RevisionEntity;
import org.hibernate.envers.RevisionMapping;

import com.cycrilabs.vuestra.agentsessions.core.audit.control.RevisionInfoListener;

@Getter
@Setter
@Entity
@RevisionEntity(RevisionInfoListener.class)
public class RevisionInfo extends RevisionMapping {
    private String modifier;
}
