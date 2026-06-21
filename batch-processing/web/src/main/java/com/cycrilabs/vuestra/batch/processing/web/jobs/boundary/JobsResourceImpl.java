package com.cycrilabs.vuestra.batch.processing.web.jobs.boundary;

import java.net.URI;
import java.util.Properties;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.JobExecutionsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.boundary.JobsService;
import com.cycrilabs.vuestra.batch.processing.api.jobs.entity.JobExecutionDTO;
import com.cycrilabs.vuestra.batch.processing.client.rest.jobs.boundary.JobsResource;
import com.cycrilabs.vuestra.batch.processing.web.jobs.control.JobUtils;

@RequiredArgsConstructor
@RequestScoped
public class JobsResourceImpl implements JobsResource {
    private final JobsService jobService;

    @Override
    public Response start(final String jobXmlName, final UriInfo uriInfo,
            final Properties jobParamsAsProps) {
        final JobExecutionDTO jobExecutionData = jobService.start(jobXmlName,
                JobUtils.jobParametersFromUriInfoAndProps(uriInfo, jobParamsAsProps));
        final URI jobExecutionDataUri =
                uriInfo.getBaseUriBuilder().path(JobExecutionsService.class).
                        path(String.valueOf(jobExecutionData.getExecutionId())).
                        build();
        jobExecutionData.setHref(jobExecutionDataUri.toString());
        return Response.created(jobExecutionDataUri).entity(jobExecutionData).build();
    }
}
