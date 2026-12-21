package com.cycrilabs.vuestra.mcp.core.infrastructure;

import static java.lang.annotation.ElementType.TYPE;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.interceptor.InterceptorBinding;

/**
 * Marks a bean whose {@code @Tool} methods are called through the MCP server. Its tools run as the
 * user of the MCP request, and failures a model can act on come back as tool errors, see
 * {@link McpToolsInterceptor}.
 */
@InterceptorBinding
@Retention(RUNTIME)
@Target(TYPE)
public @interface McpTools {
}
