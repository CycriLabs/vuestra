package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Collections;
import java.util.Map;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.command.accounting.entity.DeleteCategoryDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;

@RequestScoped
public class DeleteCategoryProcess extends BpmnProcess<DeleteCategoryDTO, Void> {
    public static final String BPMN_PROCESS_ID = "delete-transaction-category";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public Void createResponseData(final ProcessInstanceResult processResult) {
        // No response data is expected
        return null;
    }

    /**
     * Exposes the category to delete for the gateway deciding between deleting a single and all
     * categories. The variable is always set, as a missing variable fails the expression.
     */
    @Override
    public Map<String, Object> addVariables(final ProcessRequestDTO<DeleteCategoryDTO> request) {
        return Collections.singletonMap(AccountingProcessConstants.CATEGORY_ID,
                request.getData() != null ? request.getData().getCategory() : null);
    }
}
