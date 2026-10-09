package com.cycrilabs.vuestra.bpm.api.processes.control;

import java.util.Map;

import jakarta.validation.constraints.NotNull;

public interface ProcessVariableConverter {
    Object serialize(@NotNull Object data);

    <T> T deserialize(@NotNull Object data, Class<T> type);

    /**
     * Converts the variables returned by the engine back to their JSON representation, e.g.
     * variables that were serialized in an engine specific format.
     *
     * @param variables the process variables
     * @return a copy of the variables in their JSON representation
     */
    Map<String, Object> toJsonVariables(@NotNull Map<String, Object> variables);
}
