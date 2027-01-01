package com.cycrilabs.vuestra.platform.app;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.net.URI;
import java.net.URL;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;

import jakarta.ws.rs.HttpMethod;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.orchestrator.core.infrastructure.authentication.LimitedClient;

/**
 * Finds the REST endpoints of the application on its class path, so a new endpoint is covered
 * without a change here: it starts at every class with a {@code @Path} and follows the resource
 * locators.
 */
class LimitedClientEndpointsTest {
    private static final String PACKAGE = "com/cycrilabs/vuestra";
    private static final String ID = "0197d0f0-5b1c-7c1e-9d53-0a4f3f0c1b2a";

    @Test
    void opensExactlyTheRequestsOfTheUpload() throws Exception {
        final List<Endpoint> endpoints = endpoints();

        // one endpoint of each root resource, so the search itself is known to work
        assertThat(endpoints).extracting(Endpoint::toString).contains(
                "DELETE /business/command/agent-sessions/{id}",
                "GET /business/query/agent-sessions/{id}/files/{fileId}",
                "GET /public/accounting/securities/{id}/icon",
                "GET /public/calendar/feeds/{token}.ics");
        assertThat(endpoints).filteredOn(Endpoint::isOpenToTheUpload)
                .extracting(Endpoint::toString)
                .containsExactlyInAnyOrder(
                        "POST /business/command/agent-sessions",
                        "PUT /business/command/agent-sessions/{id}/files",
                        "GET /business/query/profile/me/permissions");
    }

    private static List<Endpoint> endpoints() throws Exception {
        final List<Endpoint> endpoints = new ArrayList<>();
        for (final String name : classNames()) {
            final Class<?> type = Class.forName(name, false,
                    Thread.currentThread().getContextClassLoader());
            final jakarta.ws.rs.Path path = rootPath(type);
            if (path != null) {
                collect(type, "/" + path.value(), endpoints);
            }
        }
        return endpoints;
    }

    /**
     * The path of a root resource, or {@code null} for all other types. An interface alone is no
     * resource, it can belong to a REST client.
     */
    private static jakarta.ws.rs.Path rootPath(final Class<?> type) {
        if (type.isInterface() || Modifier.isAbstract(type.getModifiers())) {
            return null;
        }
        return hierarchy(type)
                .map(candidate -> candidate.getAnnotation(jakarta.ws.rs.Path.class))
                .filter(path -> path != null)
                .findFirst().orElse(null);
    }

    private static Stream<Class<?>> hierarchy(final Class<?> type) {
        return type == null ? Stream.empty()
                            : Stream.concat(Stream.of(type),
                                    Stream.concat(Stream.of(type.getInterfaces()),
                                                    Stream.ofNullable(type.getSuperclass()))
                                            .flatMap(LimitedClientEndpointsTest::hierarchy));
    }

    private static void collect(final Class<?> resource, final String prefix,
            final List<Endpoint> endpoints) {
        hierarchy(resource).distinct().flatMap(type -> Stream.of(type.getDeclaredMethods()))
                .forEach(method -> collect(method, prefix, endpoints));
    }

    private static void collect(final Method method, final String prefix,
            final List<Endpoint> endpoints) {
        final jakarta.ws.rs.Path path = method.getAnnotation(jakarta.ws.rs.Path.class);
        final String fullPath = path == null ? prefix : prefix + "/" + path.value();
        final List<String> httpMethods = Stream.of(method.getAnnotations())
                .map(Annotation::annotationType)
                .map(type -> type.getAnnotation(HttpMethod.class))
                .filter(httpMethod -> httpMethod != null)
                .map(HttpMethod::value)
                .toList();
        httpMethods.forEach(httpMethod -> endpoints.add(
                new Endpoint(httpMethod, fullPath.replaceAll("/+", "/"))));
        if (httpMethods.isEmpty() && path != null) {
            collect(method.getReturnType(), fullPath, endpoints);
        }
    }

    private static Iterable<String> classNames() throws Exception {
        final TreeSet<String> names = new TreeSet<>();
        for (final URL url : Collections.list(
                Thread.currentThread().getContextClassLoader().getResources(PACKAGE))) {
            final URI uri = url.toURI();
            if ("jar".equals(uri.getScheme())) {
                try (FileSystem jar = FileSystems.newFileSystem(uri, Map.of())) {
                    addClassNames(jar.getPath(PACKAGE), names);
                }
            } else {
                addClassNames(Path.of(uri), names);
            }
        }
        return names;
    }

    private static void addClassNames(final Path directory, final TreeSet<String> names)
            throws IOException {
        try (Stream<Path> files = Files.walk(directory)) {
            files.map(file -> directory.relativize(file).toString())
                    .filter(file -> file.endsWith(".class"))
                    .map(file -> (PACKAGE + "/" + file.substring(0, file.length() - 6))
                            .replace('/', '.'))
                    .forEach(names::add);
        }
    }

    private record Endpoint(String method, String template) {
        private boolean isOpenToTheUpload() {
            return LimitedClient.AGENT_SESSION_UPLOAD.allows(method,
                    template.replaceAll("\\{[^}]+}", ID));
        }

        @Override
        public String toString() {
            return method + " " + template;
        }
    }
}
