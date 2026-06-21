package com.cycrilabs.vuestra.persons.web;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.persons.client.rest.Resources;
import com.cycrilabs.vuestra.persons.client.rest.dashboards.boundary.DashboardsResource;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.boundary.FloorPlansResource;
import com.cycrilabs.vuestra.persons.client.rest.persons.boundary.PersonsResource;

@RequiredArgsConstructor
@RequestScoped
public class ResourcesImpl implements Resources {
    private final PersonsResource personsResource;
    private final DashboardsResource dashboardsResource;
    private final FloorPlansResource floorPlansResource;

    @Override
    public PersonsResource persons() {
        return personsResource;
    }

    @Override
    public DashboardsResource dashboards() {
        return dashboardsResource;
    }

    @Override
    public FloorPlansResource floorPlans() {
        return floorPlansResource;
    }
}
