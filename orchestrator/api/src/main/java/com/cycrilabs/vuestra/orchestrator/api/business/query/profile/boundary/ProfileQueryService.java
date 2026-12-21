package com.cycrilabs.vuestra.orchestrator.api.business.query.profile.boundary;

import com.cycrilabs.vuestra.orchestrator.api.business.query.profile.entity.ProfilePermissionsDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface ProfileQueryService {
    PersonDTO read() throws DataNotFoundException;

    /**
     * The permissions of the current user, as resolved for this request.
     */
    ProfilePermissionsDTO readPermissions();
}
