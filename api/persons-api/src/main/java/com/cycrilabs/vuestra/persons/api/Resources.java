package com.cycrilabs.vuestra.persons.api;

import jakarta.ws.rs.Path;

import com.cycrilabs.vuestra.persons.api.dashboards.boundary.DashboardsResource;
import com.cycrilabs.vuestra.persons.api.floorplans.boundary.FloorPlansResource;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsResource;

@Path("/")
public interface Resources {
    @Path("persons")
    PersonsResource persons();

    @Path("dashboards")
    DashboardsResource dashboards();

    @Path("floor-plans")
    FloorPlansResource floorPlans();
}
