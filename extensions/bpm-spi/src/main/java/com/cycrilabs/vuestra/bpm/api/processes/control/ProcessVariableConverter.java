package com.cycrilabs.vuestra.bpm.api.processes.control;

import jakarta.validation.constraints.NotNull;

public interface ProcessVariableConverter {
    Object serialize(@NotNull Object data);

    <T> T deserialize(@NotNull Object data, Class<T> type);
}
