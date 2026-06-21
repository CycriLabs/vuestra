package com.cycrilabs.vuestra.bpm.api.processes.entity;

import java.io.Serial;

public class ClientException extends RuntimeException {
    @Serial
    private static final long serialVersionUID = 1L;

    public ClientException(final Throwable cause) {
        super(cause);
    }

    public ClientException(final String message) {
        super(message);
    }

    public ClientException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
