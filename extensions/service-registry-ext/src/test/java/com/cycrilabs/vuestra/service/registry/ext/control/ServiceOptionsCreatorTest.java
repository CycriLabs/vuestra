package com.cycrilabs.vuestra.service.registry.ext.control;

import static com.cycrilabs.vuestra.service.registry.ext.control.ServiceOptionsCreator.ENV_APPLICATION_NAME;
import static com.cycrilabs.vuestra.service.registry.ext.control.ServiceOptionsCreator.ENV_APPLICATION_VERSION;
import static com.cycrilabs.vuestra.service.registry.ext.control.ServiceOptionsCreator.ENV_HOSTNAME;
import static com.cycrilabs.vuestra.service.registry.ext.control.ServiceOptionsCreator.ENV_HOSTNAME_HEALTH;
import static com.cycrilabs.vuestra.service.registry.ext.control.ServiceOptionsCreator.ENV_HOSTNAME_SERVICE;
import static com.cycrilabs.vuestra.service.registry.ext.control.ServiceOptionsCreator.ENV_HTTP_PORT;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.vertx.ext.consul.ServiceOptions;

class ServiceOptionsCreatorTest {
    @Test
    void shouldCreateServiceOptions() {
        final ServiceOptionsCreator sut = createSut("test", "1.0.0", "8080", "", "", "");

        final int instanceId = 0;
        final ServiceOptions serviceOptions = sut.createServiceOptions(instanceId);

        assertOptions(serviceOptions, 0, "test", "1.0.0", "8080", "127.0.0.1",
                "host.docker.internal");
    }

    @Test
    void shouldCreateServiceOptions_UseProvidedHostname() {
        final ServiceOptionsCreator sut =
                createSut("projects", "0.7.0", "13456", "8015140637f7", "", "");

        final int instanceId = 3;
        final ServiceOptions serviceOptions = sut.createServiceOptions(instanceId);

        assertOptions(serviceOptions, 3, "projects", "0.7.0", "13456", "8015140637f7",
                "8015140637f7");
    }

    @Test
    void shouldCreateServiceOptions_UseProvidedServiceHostname() {
        final ServiceOptionsCreator sut =
                createSut("projects", "0.7.0", "13456", "8015140637f7", "localhost", "");

        final int instanceId = 0;
        final ServiceOptions serviceOptions = sut.createServiceOptions(instanceId);

        assertOptions(serviceOptions, 0, "projects", "0.7.0", "13456", "localhost", "8015140637f7");

    }

    @Test
    void shouldCreateServiceOptions_UseProvidedHealthHostname() {
        final ServiceOptionsCreator sut =
                createSut("projects", "0.7.0", "13456", "8015140637f7", "", "host.docker.internal");

        final int instanceId = 0;
        final ServiceOptions serviceOptions = sut.createServiceOptions(instanceId);

        assertOptions(serviceOptions, 0, "projects", "0.7.0", "13456", "8015140637f7",
                "host.docker.internal");
    }

    @Test
    void shouldCreateServiceOptions_UseProvidedServiceAndHealthHostname() {
        final ServiceOptionsCreator sut =
                createSut("projects", "0.7.0", "13456", "8015140637f7", "localhost",
                        "host.docker.internal");

        final int instanceId = 0;
        final ServiceOptions serviceOptions = sut.createServiceOptions(instanceId);

        assertOptions(serviceOptions, 0, "projects", "0.7.0", "13456", "localhost",
                "host.docker.internal");
    }

    private ServiceOptionsCreator createSut(final String applicationName,
            final String applicationVersion, final String httpPort, final String hostname,
            final String hostnameService, final String hostnameHealth) {
        final SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(KeyValuesConfigSource.config(Map.ofEntries(
                        Map.entry(ENV_APPLICATION_NAME, applicationName),
                        Map.entry(ENV_APPLICATION_VERSION, applicationVersion),
                        Map.entry(ENV_HTTP_PORT, httpPort),
                        Map.entry(ENV_HOSTNAME, hostname),
                        Map.entry(ENV_HOSTNAME_SERVICE, hostnameService),
                        Map.entry(ENV_HOSTNAME_HEALTH, hostnameHealth)
                ))).build();
        return new ServiceOptionsCreator(config);
    }

    private void assertOptions(final ServiceOptions serviceOptions, final int instanceId,
            final String applicationName, final String version, final String port,
            final String serviceHostname, final String healthHostname) {
        final String serviceId = applicationName + "-" + instanceId;
        assertEquals(serviceId, serviceOptions.getId());
        assertEquals(applicationName, serviceOptions.getName());
        assertEquals(serviceHostname, serviceOptions.getAddress());
        assertEquals(port, Integer.valueOf(serviceOptions.getPort()).toString());
        assertEquals(Map.of("version", version), serviceOptions.getMeta());
        assertEquals(serviceId + "_health_check", serviceOptions.getCheckOptions().getId());
        assertEquals(serviceId, serviceOptions.getCheckOptions().getServiceId());
        assertEquals("15s", serviceOptions.getCheckOptions().getInterval());
        assertEquals("http://" + healthHostname + ":" + port + "/q/health",
                serviceOptions.getCheckOptions().getHttp());
        assertEquals("Calls microprofile health service",
                serviceOptions.getCheckOptions().getNotes());
        assertEquals("30s", serviceOptions.getCheckOptions().getDeregisterAfter());
    }
}
