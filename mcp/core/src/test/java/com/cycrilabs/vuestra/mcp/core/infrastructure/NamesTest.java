package com.cycrilabs.vuestra.mcp.core.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.function.Function;

import org.junit.jupiter.api.Test;

import io.quarkiverse.mcp.server.ToolCallException;

class NamesTest {
    private static final List<String> STATES = List.of("To Do", "In Progress", "In Review", "Done");

    private static String resolve(final String name) {
        return Names.resolve("status", name, STATES, Function.identity());
    }

    @Test
    void prefersTheExactNameIgnoringCase() {
        assertThat(resolve(" in progress ")).isEqualTo("In Progress");
        assertThat(Names.resolve("milestone", "1.0", List.of("1.0", "1.0.1"), Function.identity()))
                .isEqualTo("1.0");
    }

    @Test
    void acceptsAUniquePartOfTheName() {
        assertThat(resolve("review")).isEqualTo("In Review");
    }

    @Test
    void listsTheMatchesOfAnAmbiguousName() {
        assertThatThrownBy(() -> resolve("in"))
                .isInstanceOf(ToolCallException.class)
                .hasMessage("The status 'in' is ambiguous. Matching values: In Progress, "
                        + "In Review");
    }

    @Test
    void listsTheValidNamesOfAnUnknownName() {
        assertThatThrownBy(() -> resolve("Doing"))
                .isInstanceOf(ToolCallException.class)
                .hasMessage("Unknown status 'Doing'. Valid values: To Do, In Progress, In Review, "
                        + "Done");
        assertThatThrownBy(() -> Names.resolve("milestone", "1.0", List.of(), Function.identity()))
                .hasMessage("Unknown milestone '1.0'. Valid values: none");
    }
}
