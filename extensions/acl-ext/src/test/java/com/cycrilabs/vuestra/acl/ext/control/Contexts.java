package com.cycrilabs.vuestra.acl.ext.control;

import java.util.List;
import java.util.UUID;

import com.cycrilabs.vuestra.acl.ext.context.AccessContext;
import com.cycrilabs.vuestra.acl.ext.context.OrganizationMembership;

/**
 * A person employed by four organizations: admin of an active and of an archived one, employee
 * of an active and of an archived one.
 */
final class Contexts {
    static final UUID ME = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    static final UUID OTHER = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    static final UUID ADMIN_ORG = UUID.fromString("00000000-0000-0000-0000-000000000001");
    static final UUID EMPLOYEE_ORG = UUID.fromString("00000000-0000-0000-0000-000000000002");
    static final UUID ARCHIVED_ADMIN_ORG = UUID.fromString("00000000-0000-0000-0000-000000000003");
    static final UUID ARCHIVED_EMPLOYEE_ORG =
            UUID.fromString("00000000-0000-0000-0000-000000000004");
    static final UUID FOREIGN_ORG = UUID.fromString("00000000-0000-0000-0000-000000000005");

    static final AccessContext CONTEXT = AccessContext.of(ME, List.of(
            new OrganizationMembership(ADMIN_ORG, true, true),
            new OrganizationMembership(EMPLOYEE_ORG, false, true),
            new OrganizationMembership(ARCHIVED_ADMIN_ORG, true, false),
            new OrganizationMembership(ARCHIVED_EMPLOYEE_ORG, false, false)));

    /**
     * A login without a person.
     */
    static final AccessContext WITHOUT_PERSON = AccessContext.of(null, List.of());

    private Contexts() {
    }
}
