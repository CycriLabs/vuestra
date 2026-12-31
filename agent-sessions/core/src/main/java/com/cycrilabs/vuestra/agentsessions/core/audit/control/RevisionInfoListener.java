package com.cycrilabs.vuestra.agentsessions.core.audit.control;

import jakarta.enterprise.inject.spi.CDI;

import org.hibernate.envers.RevisionListener;

import com.cycrilabs.vuestra.agentsessions.core.audit.entity.RevisionInfo;
import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser;

public class RevisionInfoListener implements RevisionListener {
    @Override
    public void newRevision(final Object revisionEntity) {
        // see https://github.com/quarkusio/quarkus/issues/8268 for details
        final AuthenticatedUser authenticatedUser =
                CDI.current().select(AuthenticatedUser.class).get();
        final RevisionInfo revisionInfo = (RevisionInfo) revisionEntity;
        revisionInfo.setModifier(authenticatedUser.getCreator());
    }
}
