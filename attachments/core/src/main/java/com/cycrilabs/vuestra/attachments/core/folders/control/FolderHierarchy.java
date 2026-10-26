package com.cycrilabs.vuestra.attachments.core.folders.control;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

/**
 * Rules of the folder hierarchy.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FolderHierarchy {
    /**
     * Resolves the parent of a folder.
     */
    @FunctionalInterface
    public interface ParentResolver {
        /**
         * @return the ID of the parent, {@code null} for a top level folder
         * @throws DataNotFoundException if the folder does not exist
         */
        UUID parentOf(UUID id) throws DataNotFoundException;
    }

    /**
     * Checks whether the folder can be moved into the given parent, i.e. the parent is neither the
     * folder itself nor one of its descendants.
     */
    public static boolean isValidParent(final UUID id, final UUID parentId,
            final ParentResolver parents) throws DataNotFoundException {
        final Set<UUID> visited = new HashSet<>();
        UUID current = parentId;
        while (current != null && visited.add(current)) {
            if (current.equals(id)) {
                return false;
            }
            current = parents.parentOf(current);
        }
        return true;
    }
}
