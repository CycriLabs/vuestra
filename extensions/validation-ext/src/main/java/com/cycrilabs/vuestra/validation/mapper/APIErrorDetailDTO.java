package com.cycrilabs.vuestra.validation.mapper;

import java.io.Serial;
import java.io.Serializable;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Class providing details on API errors. Always transmitted within an {@link APIErrorDTO}.
 */
@Setter
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
public class APIErrorDetailDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1;

    /**
     * An error code that can be used to find more details on the origin of the error.
     * TODO(Marc): create a concept how this related to the error code in {@link APIErrorDTO}
     */
    private String errorCode;
    /**
     * Error message of this error detail related to the overall error. Could be, e.g. the message
     * of a constraint violation.
     */
    private String detail;
    /**
     * Pointer to the origin of the error. For example, for constraint violations, this is the
     * validated field.
     */
    private String source;
    /**
     * The value that caused the error.
     */
    private Object value;
}
