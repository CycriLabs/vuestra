package com.cycrilabs.vuestra.persons.api.organizations.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.organizations.entity.CreateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateOrganizationDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonStatus;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Organizations of the current person. Organizations the person is not employed by are reported
 * as not found; missing roles raise an
 * {@link com.cycrilabs.vuestra.persons.api.organizations.entity.OrganizationAccessDeniedException}
 * and changes of archived organizations an
 * {@link com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidOrganizationException}.
 */
public interface OrganizationsService {
    /**
     * Create an organization owned by the current person. Its email is a contact address and may
     * equal the email of a person or of another organization.
     */
    OrganizationDTO create(CreateOrganizationDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException;

    /**
     * Read the organizations the current person is employed by, optionally limited to the given
     * status.
     */
    ListDTO<OrganizationDTO> readMine(PersonStatus status);

    OrganizationDTO read(UUID id) throws DataNotFoundException;

    /**
     * Update an active organization; requires the role admin or owner.
     */
    OrganizationDTO update(UUID id, UpdateOrganizationDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException;

    /**
     * Archive an organization, making it read-only; requires the role owner.
     */
    OrganizationDTO archive(UUID id) throws DataNotFoundException;

    /**
     * Restore an archived organization; requires the role owner.
     */
    OrganizationDTO restore(UUID id) throws DataNotFoundException;
}
