package com.cycrilabs.vuestra.orchestrator.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import com.cycrilabs.vuestra.orchestrator.client.rest.Resources;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.BusinessResource;

@RequestScoped
public class ApiCompositionResourceImpl implements Resources {
    private final BusinessResource businessResource;

    @Inject
    public ApiCompositionResourceImpl(final BusinessResource businessResource) {
        this.businessResource = businessResource;
    }

    @Override
    public BusinessResource business() {
        return businessResource;
    }
}
