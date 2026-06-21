package com.cycrilabs.vuestra.timelogs.api;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(baseUri = "stork://time-logs-server")
public interface TimeLogsClient extends Resources {
}
