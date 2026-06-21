package com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary;

import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProfileQueryService {
    PersonDTO read() throws DataNotFoundException;
}
