package com.cycrilabs.vuestra.bpm.api.processes.boundary;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessErrorResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessResponseMetadataDTO;

/**
 * This class is responsible for starting a BPMN process. It must be implemented for each underlying
 * BPMN engine.
 */
public interface ProcessStarter {
    /**
     * Starts a process of the given type without any custom variables.
     *
     * @param processType the type of the process to start
     * @param <T> the type of the process
     * @param <P> the type of the process request
     * @param <R> the type of the process response
     * @return the response of the process
     */
    default <T extends BpmnProcess<P, R>, P, R> ProcessResponseDTO<R> startProcess(
            final Class<T> processType) {
        return startProcess(processType, Collections.emptyMap());
    }

    /**
     * Starts a process of the given type with the given request payload and without any custom
     * variables.
     *
     * @param processType the type of the process to start
     * @param request the request payload for the process
     * @param <T> the type of the process
     * @param <P> the type of the process request
     * @param <R> the type of the process response
     * @return the response of the process
     */
    default <T extends BpmnProcess<P, R>, P, R> ProcessResponseDTO<R> startProcess(
            final Class<T> processType, final ProcessRequestDTO<P> request) {
        return startProcess(processType, request, Collections.emptyMap());
    }

    /**
     * Starts a process of the given type with the given custom variables and without any request
     * payload.
     *
     * @param processType the type of the process to start
     * @param customVariables the custom variables for the process
     * @param <T> the type of the process
     * @param <P> the type of the process request
     * @param <R> the type of the process response
     * @return the response of the process
     */
    default <T extends BpmnProcess<P, R>, P, R> ProcessResponseDTO<R> startProcess(
            final Class<T> processType, final Map<String, Object> customVariables) {
        return startProcess(processType, null, customVariables);
    }

    /**
     * Starts a process of the given type with the given request payload and custom variables.
     *
     * @param processType the type of the process to start
     * @param request the request payload for the process
     * @param customVariables the custom variables for the process
     * @param <T> the type of the process
     * @param <P> the type of the process request
     * @param <R> the type of the process response
     * @return the response of the process
     */
    <T extends BpmnProcess<P, R>, P, R> ProcessResponseDTO<R> startProcess(
            final Class<T> processType, final ProcessRequestDTO<P> request,
            final Map<String, Object> customVariables);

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
        response.getMetadata().setProcessInstanceId(process.getProcessId());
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
            final ProcessInstanceResult processResult, final ProcessResponseDTO<R> response) {
        // TODO: if the variables contain an error, an exception should be thrown here
        response.setMetadata(new ProcessResponseMetadataDTO());
        response.getMetadata().setProcessId(String.valueOf(processResult.getProcessInstanceKey()));
        response.setData(process.createResponseData(processResult));
        return response;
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
            final ProcessInstanceResult processResult, final ProcessResponseDTO<?> response) {
        final ProcessErrorResponseDTO errorResponse = new ProcessErrorResponseDTO();
        errorResponse.setMetadata(response.getMetadata());
        errorResponse.setData(processResult.getVariable(ProcessConstants.ERROR_PAYLOAD));
        return new WebApplicationException(Response.status(Response.Status.BAD_REQUEST)
                .entity(errorResponse)
                .build());
    }
}
