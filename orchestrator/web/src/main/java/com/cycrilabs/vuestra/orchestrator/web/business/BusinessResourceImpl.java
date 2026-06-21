package com.cycrilabs.vuestra.orchestrator.web.business;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.client.rest.business.BusinessResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.command.CommandResource;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.QueryResource;

@RequiredArgsConstructor
@RequestScoped
public class BusinessResourceImpl implements BusinessResource {
    private final QueryResource queryResource;
    private final CommandResource commandResource;

    @Override
    public QueryResource query() {
        return queryResource;
    }

    @Override
    public CommandResource command() {
        return commandResource;
    }
}
