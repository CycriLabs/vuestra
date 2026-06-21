package com.cycrilabs.vuestra.security.ext.user;

import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@RequestScoped
public class AuthenticatedUser {
    private String rawToken;
    private String email;
    /**
     * Username based on the provided JWT token. May be different from the person ID and person
     * data, if e.g. a request is made from a service account.
     */
    private String preferredUsername;
    /**
     * The ID of the person that created the original request. Typically, this is the same person
     * ID as the authenticated user, but in some cases (e.g. service accounts acting on behalf of
     * users) it may differ.
     */
    private String personId;
    private Map<String, Object> personData;

    public String getCreator() {
        return personId;
    }
}
