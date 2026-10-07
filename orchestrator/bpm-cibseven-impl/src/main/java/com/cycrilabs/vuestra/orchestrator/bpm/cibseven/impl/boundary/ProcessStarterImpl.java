package com.cycrilabs.vuestra.orchestrator.bpm.cibseven.impl.boundary;

import java.time.LocalDateTime;
import java.util.Map;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import lombok.RequiredArgsConstructor;

import org.cibseven.bpm.engine.RuntimeService;
import org.cibseven.bpm.engine.runtime.ProcessInstanceWithVariables;

import com.cycrilabs.vuestra.bpm.api.processes.boundary.ProcessStarter;
import com.cycrilabs.vuestra.bpm.api.processes.control.JsonMapper;
import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessFactory;
import com.cycrilabs.vuestra.bpm.api.processes.control.ProcessVariableCreator;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;
import com.cycrilabs.vuestra.orchestrator.bpm.cibseven.impl.control.CibsevenProcessVariableConverter;

/**
 * This class is responsible for starting a process in the CIB seven engine. It uses the
 * {@link ProcessFactory} to get the correct process instance
 */
@RequiredArgsConstructor
@RequestScoped
public class ProcessStarterImpl implements ProcessStarter {
    private final JsonMapper jsonMapper;
    private final ProcessFactory processFactory;
    private final RuntimeService runtimeService;
    private final ProcessVariableCreator processVariableCreator;

    /**
     * Starts a process of the given type with the given request payload and custom variables.
     *
     * @param processType the type of the process to start
     * @param request the request payload for the process
     * @param inputVariables additional input variables for the process
     * @param <T> the type of the process
     * @param <P> the type of the process request
     * @param <R> the type of the process response
     * @return the response of the process
     */
    @Override
    public <T extends BpmnProcess<P, R>, P, R> ProcessResponseDTO<R> startProcess(
            final Class<T> processType, final ProcessRequestDTO<P> request,
            final Map<String, Object> inputVariables) {
        final T process = processFactory.getInstance(processType);
        final ProcessResponseDTO<R> processResponse = prepareResponse(process);
        final Map<String, Object> processVariables = processVariableCreator.<T, P, R>builder()
                .withProcess(process)
                .withRequest(request)
                .withGeneralVariables()
                .withInputVariables(inputVariables)
                .build();
        final ProcessInstanceWithVariables processInstanceResult =
                runtimeService.createProcessInstanceByKey(process.getProcessId())
                        .setVariables(processVariables)
                        .executeWithVariablesInReturn();

        if (processInstanceResult.getVariables().containsKey(ProcessConstants.ERROR_PAYLOAD)) {
            throw createErrorResponse(process, processInstanceResult, processResponse);
        }
        return finalizeResponse(process, processInstanceResult, processResponse);
    }

    /**
     * Prepares the response object for the given process. The response does not yet contain the
     * actual result of the process execution.
     *
     * @param process the process for which to prepare the response
     * @param <R> the type of the process response
     * @return the prepared response object
     */
    private <R> ProcessResponseDTO<R> prepareResponse(final BpmnProcess<?, R> process) {
        final ProcessResponseDTO<R> response = new ProcessResponseDTO<>();
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.getMetadata().setProcessId(process.getProcessId());
        response.getMetadata().setProcessStartTime(LocalDateTime.now());
        return response;
    }

    /**
     * Finalizes the response object for the given process. The response now contains the actual
     * result of the process execution.
     *
     * @param process the process for which to finalize the response
     * @param processResult the result of the process execution
     * @param response the response object to finalize
     * @param <R> the type of the process response
     * @return the finalized response object
     */
    private <R> ProcessResponseDTO<R> finalizeResponse(final BpmnProcess<?, R> process,
            final ProcessInstanceWithVariables processResult,
            final ProcessResponseDTO<R> response) {
        response.getMetadata().setProcessInstanceId(processResult.getProcessInstanceId());
        response.setData(process.createResponseData(mapProcessResult(processResult)));
        return response;
    }

    private ProcessInstanceResult mapProcessResult(
            final ProcessInstanceWithVariables processResult) {
        return new ProcessInstanceResult(
                jsonMapper,
                processResult.getProcessInstanceId(),
                processResult.getProcessDefinitionId(),
                processResult.getCaseInstanceId(),
                processResult.getProcessDefinitionKey(),
                jsonMapper.toJson(
                        CibsevenProcessVariableConverter.toJsonVariables(
                                processResult.getVariables())),
                processResult.getTenantId()
        );
    }

    /**
     * Finalizes the response object for the given process in case of an error. The response now
     * contains the error message.
     *
     * @param process the process for which to finalize the response
     * @param processResult the result of the process execution
     * @param response the response object to finalize
     * @return the exception response object
     */
    private WebApplicationException createErrorResponse(final BpmnProcess<?, ?> process,
            final ProcessInstanceWithVariables processResult,
            final ProcessResponseDTO<?> response) {
        final ProcessErrorResponseDTO errorResponse = new ProcessErrorResponseDTO();
        errorResponse.setMetadata(response.getMetadata());
        errorResponse.setData(jsonMapper.fromJson(
                CibsevenProcessVariableConverter.toJsonVariables(processResult.getVariables())
                        .get(ProcessConstants.ERROR_PAYLOAD)
                        .toString(),
                ProcessErrorDTO.class));
        return new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                .entity(errorResponse)
                .build());
    }
}
