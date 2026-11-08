package com.cycrilabs.vuestra.orchestrator.web.business.query.floorplans.boundary;

import java.util.List;

import jakarta.enterprise.context.RequestScoped;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.orchestrator.api.business.query.floorplans.boundary.ColleaguesQueryService;
import com.cycrilabs.vuestra.orchestrator.client.rest.business.query.floorplans.boundary.ColleaguesQueryResource;
import com.cycrilabs.vuestra.persons.api.floorplans.entity.FavouriteColleagueDTO;

@RequiredArgsConstructor
@RequestScoped
public class ColleaguesQueryResourceImpl implements ColleaguesQueryResource {
    private final ColleaguesQueryService service;

    @Override
    public List<FavouriteColleagueDTO> read() {
        return service.readFavourites();
    }
}
