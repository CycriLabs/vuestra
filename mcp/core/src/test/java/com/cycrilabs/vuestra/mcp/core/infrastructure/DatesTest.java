package com.cycrilabs.vuestra.mcp.core.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;

import io.quarkiverse.mcp.server.ToolCallException;

class DatesTest {
    @Test
    void parsesDatesAndDateTimes() {
        assertThat(Dates.parse("due date", "2026-12-31"))
                .isEqualTo(LocalDateTime.of(2026, 12, 31, 0, 0));
        assertThat(Dates.parse("due date", " 2026-12-31T17:30 "))
                .isEqualTo(LocalDateTime.of(2026, 12, 31, 17, 30));
    }

    @Test
    void returnsNullWithoutValue() {
        assertThat(Dates.parse("due date", null)).isNull();
        assertThat(Dates.parse("due date", " ")).isNull();
    }

    @Test
    void rejectsOtherFormats() {
        assertThatThrownBy(() -> Dates.parse("due date", "31.12.2026"))
                .isInstanceOf(ToolCallException.class)
                .hasMessage("Invalid due date '31.12.2026': use an ISO date like 2026-12-31");
    }
}
