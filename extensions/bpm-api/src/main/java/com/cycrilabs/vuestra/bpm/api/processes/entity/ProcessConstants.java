package com.cycrilabs.vuestra.bpm.api.processes.entity;

import lombok.NoArgsConstructor;

@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class ProcessConstants {
    /**
     * Specifies the key for any technical entity ID (e.g. UUID) in the process variables. Refers
     * e.g. to the entity that should be updated.
     */
    public static final String ENTITY_ID = "id";

    /**
     * Specifies the key for the payload in the process variables which refers to the data portion
     * of the input, see {@link ProcessRequestDTO#getData()}.
     */
    public static final String PAYLOAD = "payload";

    /**
     * Specifies the key for the process creator in the process variables.
     */
    public static final String PROCESS_CREATOR = "processCreator";

    /**
     * Specifies the key for the business entity key that is the main entity within a process.
     */
    public static final String BUSINESS_KEY = "businessKey";

    /**
     * Specifies the key for the business entity type that is the main entity within a process.
     */
    public static final String BUSINESS_ENTITY_TYPE = "businessEntityType";

    /**
     * Specifies the key for the result in the process variables which refers to the result of the
     * process execution. Can be used as the default target, but must not necessarily be available.
     */
    public static final String PROCESS_RESULT = "result";

    /**
     * Specifies the key for the error payload in the process variables which refers to the error
     * payload of the process execution. If an error occurred, this key will be set.
     */
    public static final String ERROR_PAYLOAD = "errorPayload";

    /**
     * Specifies the process context key for validate only.
     */
    public static final String VALIDATE_ONLY = "validateOnly";
}
