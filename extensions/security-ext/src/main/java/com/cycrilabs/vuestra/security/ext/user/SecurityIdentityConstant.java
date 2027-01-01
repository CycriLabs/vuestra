package com.cycrilabs.vuestra.security.ext.user;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityIdentityConstant {
    public static final String PERSON_ID = "vuestra.personId";
    public static final String PERSON = "vuestra.person";
    /**
     * What the token of the identity is limited to; absent if it is not limited.
     */
    public static final String LIMITED_TO = "vuestra.limitedTo";

    public static final String HEADER_PERSON_ID = "X-PersonId";
}
