package com.cycrilabs.vuestra.orchestrator.bpm.cibseven.impl.control;

import jakarta.enterprise.context.ApplicationScoped;

import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableConverter;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

@ApplicationScoped
public class CibsevenProcessVariableConverter implements ProcessVariableConverter {
    @Override
    public Object serialize(final Object data) {
        if (data.getClass().isPrimitive()) {
            return data;
        }
        return JsonUtil.toJson(data);
    }

    @Override
    public <T> T deserialize(final Object data, final Class<T> type) {
        if (type.isPrimitive() && type.isInstance(data)) {
            return type.cast(data);
        }

        if (type.isInstance(data)) {
            return type.cast(data);
        }

        if (type == String.class && data instanceof String) {
            return type.cast(data);
        }

        return JsonUtil.fromJson(data.toString(), type);
    }
}
