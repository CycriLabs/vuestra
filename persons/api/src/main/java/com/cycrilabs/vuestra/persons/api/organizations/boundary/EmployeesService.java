package com.cycrilabs.vuestra.persons.api.organizations.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.persons.api.organizations.entity.AddEmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeeDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.EmployeesRequestDTO;
import com.cycrilabs.vuestra.persons.api.organizations.entity.UpdateEmploymentDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Employees of an organization of the current person, with the same access rules as
 * {@link OrganizationsService}. Changes require the role admin or owner and an active
 * organization. Only owners grant or revoke the role owner, i.e. make an employee owner or end
 * the active ownership of an employee by changing the role, ending or removing the employment;
 * the last active owner cannot be demoted, ended or removed
 * ({@link com.cycrilabs.vuestra.persons.api.organizations.entity.InvalidEmploymentException}).
 */
public interface EmployeesService {
    ListDTO<EmployeeDTO> list(UUID organizationId, EmployeesRequestDTO request)
            throws DataNotFoundException;

    /**
     * Employ a person; fails if the person is already or was employed by the organization.
     */
    EmployeeDTO add(UUID organizationId, AddEmployeeDTO dto)
            throws DataNotFoundException, DuplicateEntityKeyException;

    EmployeeDTO update(UUID organizationId, UUID employmentId, UpdateEmploymentDTO dto)
            throws DataNotFoundException;

    /**
     * Delete an employment; the person is kept.
     */
    void remove(UUID organizationId, UUID employmentId) throws DataNotFoundException;
}
