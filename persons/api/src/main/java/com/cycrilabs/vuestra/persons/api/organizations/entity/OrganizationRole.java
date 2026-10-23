package com.cycrilabs.vuestra.persons.api.organizations.entity;

/**
 * Role of an employee within an organization.
 */
public enum OrganizationRole {
    /**
     * Owns the organization; may archive and restore it and grant or revoke the owner role.
     */
    OWNER,
    /**
     * Manages the organization and its employees.
     */
    ADMIN,
    EMPLOYEE
}
