package com.cycrilabs.vuestra.orchestrator.api.business.query.access.boundary;

import com.cycrilabs.vuestra.acl.ext.dto.PrincipalDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;

/**
 * Persons and organizations the current user can share entities with. Available to every user, so
 * it does not reveal persons the user has no relation to.
 */
public interface PrincipalsQueryService {
    /**
     * The active organizations of the current person and the person's colleagues whose name or
     * email contains the search, organizations first; any other person only if the search is
     * exactly their email.
     *
     * @param search
     *         {@code null} or blank for all organizations and the first colleagues
     */
    ListDTO<PrincipalDTO> search(String search);
}
