package com.cycrilabs.vuestra.attachments.core.folders.control;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

class FolderHierarchyTest {
    private final UUID root = UUID.randomUUID();
    private final UUID child = UUID.randomUUID();
    private final UUID grandChild = UUID.randomUUID();
    private final UUID other = UUID.randomUUID();
    private final Map<UUID, UUID> parents = new HashMap<>();

    FolderHierarchyTest() {
        parents.put(root, null);
        parents.put(child, root);
        parents.put(grandChild, child);
        parents.put(other, null);
    }

    private UUID parentOf(final UUID id) throws DataNotFoundException {
        if (!parents.containsKey(id)) {
            throw new DataNotFoundException("not found");
        }
        return parents.get(id);
    }

    @Test
    void allowsMovingIntoAnotherBranch() throws DataNotFoundException {
        assertThat(FolderHierarchy.isValidParent(child, other, this::parentOf)).isTrue();
        assertThat(FolderHierarchy.isValidParent(other, grandChild, this::parentOf)).isTrue();
    }

    @Test
    void rejectsMovingIntoItselfOrADescendant() throws DataNotFoundException {
        assertThat(FolderHierarchy.isValidParent(root, root, this::parentOf)).isFalse();
        assertThat(FolderHierarchy.isValidParent(root, grandChild, this::parentOf)).isFalse();
        assertThat(FolderHierarchy.isValidParent(child, grandChild, this::parentOf)).isFalse();
    }

    @Test
    void failsForAnUnknownParent() {
        assertThatThrownBy(() -> FolderHierarchy.isValidParent(root, UUID.randomUUID(),
                this::parentOf)).isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void stopsAtCyclesInTheStoredHierarchy() throws DataNotFoundException {
        parents.put(root, grandChild);

        assertThat(FolderHierarchy.isValidParent(other, child, this::parentOf)).isTrue();
    }
}
