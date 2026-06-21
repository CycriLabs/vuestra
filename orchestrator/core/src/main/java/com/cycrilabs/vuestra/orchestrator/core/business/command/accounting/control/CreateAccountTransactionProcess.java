package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.control;

import java.util.Map;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.accounting.api.transactions.entity.CreateTransactionDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.TransactionDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.BpmnProcess;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessInstanceResult;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessRequestDTO;
import com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity.AccountingProcessConstants;

@RequestScoped
public class CreateAccountTransactionProcess
        extends BpmnProcess<CreateTransactionDTO, TransactionDTO> {
    public static final String BPMN_PROCESS_ID = "create-account-transaction";

    @Override
    public String getProcessId() {
        return BPMN_PROCESS_ID;
    }

    @Override
    public TransactionDTO createResponseData(final ProcessInstanceResult processResult) {
        final Map<String, Object> variables = processResult.getVariablesAsMap();
        return processVariableConverter.deserialize(variables.get(ProcessConstants.PROCESS_RESULT),
                TransactionDTO.class);
    }

    /**
     * TODO:
     * the request data is passed to the process as a variable in addition to common payload
     * variable, to be able to use the work for transaction creation as a shared task
     * however, this duplicates the data and make usage more complex
     * perhaps there is another idea to handle this, in any case,
     * {@link SharedReceiptProcessWorker#parseReceiptTransaction(UUID)} has to be
     * adapted as well
     */
    @Override
    public Map<String, Object> addVariables(
            final ProcessRequestDTO<CreateTransactionDTO> request) {
        return Map.of(
                AccountingProcessConstants.CREATE_ACCOUNT_TRANSACTION,
                processVariableConverter.serialize(request.getData())
        );
    }
}
