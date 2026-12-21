package com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.json.JsonString;

import lombok.RequiredArgsConstructor;

import org.eclipse.microprofile.jwt.Claims;
import org.eclipse.microprofile.jwt.JsonWebToken;

import com.cycrilabs.vuestra.access.api.permissions.boundary.PermissionsService;
import com.cycrilabs.vuestra.persons.api.persons.boundary.PersonsService;
import com.cycrilabs.vuestra.persons.api.persons.entity.ConnectLoginDTO;
import com.cycrilabs.vuestra.persons.api.persons.entity.PersonDTO;
import com.cycrilabs.vuestra.security.ext.user.SecurityIdentityConstant;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

import io.quarkus.logging.Log;
import io.quarkus.security.identity.SecurityIdentity;
import io.quarkus.security.runtime.QuarkusSecurityIdentity;

/**
 * Resolves the person of a login by the email of its token and adds it to the identity. Logins
 * without person get one on their first request; tokens without email, e.g. of service accounts,
 * are only looked up by their principal name.
 *
 * <p>The permissions of the person's roles become the roles of the identity, so services check
 * them with {@code @RolesAllowed}. Roles in the token are not used (see
 * {@code quarkus.oidc.roles.role-claim-path}); an identity without person has no roles.
 */
@RequiredArgsConstructor
@ApplicationScoped
class PersonEntityAugmentor {
    private final PersonsService personsService;
    private final PermissionsService permissionsService;

    @ActivateRequestContext
    public SecurityIdentity augment(final SecurityIdentity identity) {
        final QuarkusSecurityIdentity.Builder builder = QuarkusSecurityIdentity.builder(identity);
        final ConnectLoginDTO login = toLogin(identity);

        try {
            final PersonDTO entity = login == null
                                     ? personsService.readByEmail(identity.getPrincipal().getName())
                                     : connect(login);
            builder.addAttribute(SecurityIdentityConstant.PERSON_ID, entity.getId());
            builder.addAttribute(SecurityIdentityConstant.PERSON, JsonUtil.toMap(entity));
            addPermissions(builder, entity, login);
        } catch (final Exception e) {
            Log.infof("No connected user found for %s: %s", identity.getPrincipal().getName(),
                    e.getMessage());
        }

        return builder.build();
    }

    private void addPermissions(final QuarkusSecurityIdentity.Builder builder,
            final PersonDTO person, final ConnectLoginDTO login) {
        final String email = login == null ? person.getEmail() : login.getEmail();
        try {
            builder.addRoles(permissionsService.resolve(person.getId(), email));
        } catch (final Exception e) {
            Log.warnf(e, "Permissions of person %s could not be resolved", person.getId());
        }
    }

    private PersonDTO connect(final ConnectLoginDTO login) throws DuplicateEntityKeyException {
        try {
            return personsService.connectLogin(login);
        } catch (final DuplicateEntityKeyException e) {
            // a concurrent first request of the same login may have created the person meanwhile
            return personsService.connectLogin(login);
        }
    }

    /**
     * The login data of the token, or {@code null} if the token has no email.
     */
    static ConnectLoginDTO toLogin(final SecurityIdentity identity) {
        if (!(identity.getPrincipal() instanceof final JsonWebToken token)) {
            return null;
        }
        final String email = claim(token, Claims.email.name());
        if (email == null) {
            return null;
        }

        final ConnectLoginDTO login = new ConnectLoginDTO();
        login.setEmail(email);
        final String firstName = claim(token, Claims.given_name.name());
        // the first name is required; fall back to the local part of the email
        login.setFirstName(firstName == null ? email.split("@", 2)[0] : firstName);
        login.setLastName(claim(token, Claims.family_name.name()));
        return login;
    }

    private static String claim(final JsonWebToken token, final String name) {
        final Object value = token.getClaim(name);
        if (value == null) {
            return null;
        }
        final String text = (value instanceof final JsonString string ? string.getString()
                                                                      : value.toString()).strip();
        return text.isEmpty() ? null : text;
    }
}
