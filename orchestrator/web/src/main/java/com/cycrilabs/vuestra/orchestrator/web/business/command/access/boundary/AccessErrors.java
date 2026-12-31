package com.cycrilabs.vuestra.orchestrator.web.business.command.access.boundary;

import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import com.cycrilabs.vuestra.access.api.roles.boundary.InvalidRoleRequestException;
import com.cycrilabs.vuestra.acl.ext.control.InvalidAccessException;
import com.cycrilabs.vuestra.jax.rs.ext.mappers.ConflictException;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

/**
 * Answers the exceptions of the role administration and of sharing entities: unknown roles,
 * persons, assignments and entities with 404, rule violations with 400 and names or keys already
 * taken with 409, each with the message for the user.
 */
public final class AccessErrors {
    private AccessErrors() {
    }

    public static <T> T answer(final Call<T> call) {
        try {
            return call.run();
        } catch (final DataNotFoundException e) {
            throw new NotFoundException(e.getMessage());
        } catch (final InvalidRoleRequestException | InvalidAccessException e) {
            throw new BadRequestException(e.getMessage());
        } catch (final DuplicateEntityKeyException e) {
            throw new ConflictException(e.getMessage());
        }
    }

    @FunctionalInterface
    public interface Call<T> {
        T run() throws DataNotFoundException, InvalidRoleRequestException,
                DuplicateEntityKeyException;
    }
}
