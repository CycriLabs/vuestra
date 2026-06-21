package com.cycrilabs.vuestra.jax.rs.ext.mappers;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.Set;

import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Request;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;

import org.jboss.resteasy.core.ExceptionHandler;
import org.jboss.resteasy.mock.MockHttpRequest;
import org.jboss.resteasy.spi.HttpRequest;
import org.jboss.resteasy.spi.ResteasyProviderFactory;
import org.junit.jupiter.api.BeforeEach;

public abstract class AbstractExceptionMapperTestBase {
    protected ExceptionHandler exceptionHandler;
    protected HttpRequest httpRequest;

    @BeforeEach
    void init() throws Exception {
        final UriInfo uriInfo = createUriInfo();
        final Request request = createRequest();
        final HttpHeaders httpHeaders = createHttpHeaders();

        final Set<String> unwrappedExceptions = new HashSet<>();
        final ResteasyProviderFactory factory = ResteasyProviderFactory.newInstance();
        factory.registerProvider(getMapper());
        factory.getContextInjectors().put(UriInfo.class, (aClass, type, annotations) -> uriInfo);
        factory.getContextInjectors().put(Request.class, (aClass, type, annotations) -> request);
        factory.getContextInjectors()
                .put(HttpHeaders.class, (aClass, type, annotations) -> httpHeaders);

        exceptionHandler = new ExceptionHandler(factory, unwrappedExceptions);
        httpRequest = MockHttpRequest.get(uriInfo.getRequestUri().getPath());
    }

    private UriInfo createUriInfo() throws URISyntaxException {
        final URI uri = new URI("/projects");
        final UriInfo uriInfo = mock(UriInfo.class);
        when(uriInfo.getRequestUri()).thenReturn(uri);
        return uriInfo;
    }

    private Request createRequest() {
        final Request request = mock(Request.class);
        when(request.getMethod()).thenReturn("POST");
        return request;
    }

    private HttpHeaders createHttpHeaders() {
        return mock(HttpHeaders.class);
    }

    protected abstract Class<? extends ExceptionMapper<?>> getMapper();
}
