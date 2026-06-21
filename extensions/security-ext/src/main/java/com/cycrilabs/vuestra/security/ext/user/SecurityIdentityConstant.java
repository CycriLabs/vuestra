package com.cycrilabs.vuestra.security.ext.user;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class SecurityIdentityConstant {
    public static final String PERSON_ID = "vuestra.personId";
    public static final String PERSON = "vuestra.person";

    public static final String HEADER_PERSON_ID = "X-PersonId";
}
