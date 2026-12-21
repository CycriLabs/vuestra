package com.cycrilabs.vuestra.mcp.core.infrastructure;

import java.util.Optional;

import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.security.ext.user.AuthenticatedUserInitializer;

import io.quarkiverse.mcp.server.ToolCallException;

/**
 * Prepares the call of an MCP tool and translates its failures.
 * <p>
 * MCP requests do not pass the JAX-RS filters, so the request-scoped
 * {@link com.cycrilabs.vuestra.security.ext.user.AuthenticatedUser} is filled here. The services
 * and BPM processes then see the same user as for a REST request.
 * <p>
 * Failures caused by the input (unknown entities, validation and process errors) become
 * {@link ToolCallException}s, which the MCP server returns as tool results with {@code isError},
 * so the model can correct the call. Everything else stays a protocol error.
 */
@McpTools
@Interceptor
@Priority(Interceptor.Priority.PLATFORM_AFTER)
@RequiredArgsConstructor
public class McpToolsInterceptor {
    private final AuthenticatedUserInitializer authenticatedUserInitializer;

    @AroundInvoke
    Object invoke(final InvocationContext context) throws Exception {
        authenticatedUserInitializer.initialize();
        try {
            return context.proceed();
        } catch (final ToolCallException e) {
            throw e;
        } catch (final Exception e) {
            final Optional<String> message = ToolErrors.describe(e);
            if (message.isPresent()) {
                throw new ToolCallException(message.get(), e);
            }
            throw e;
        }
    }
}
