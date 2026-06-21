package com.cycrilabs.vuestra.persons.client.rest;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.persons.client.rest.dashboards.boundary.DashboardsResource;
import com.cycrilabs.vuestra.persons.client.rest.floorplans.boundary.FloorPlansResource;
import com.cycrilabs.vuestra.persons.client.rest.persons.boundary.PersonsResource;

@Path("/")
public interface Resources {
    @Path("persons")
    PersonsResource persons();

    @Path("dashboards")
    DashboardsResource dashboards();

    @Path("floor-plans")
    FloorPlansResource floorPlans();
}
