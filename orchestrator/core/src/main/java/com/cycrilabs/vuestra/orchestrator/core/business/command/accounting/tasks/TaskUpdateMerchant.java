package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.tasks;

import java.text.MessageFormat;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.merchants.boundary.MerchantsService;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.MerchantDTO;
import com.cycrilabs.vuestra.accounting.api.merchants.entity.UpdateMerchantDTO;
import com.cycrilabs.vuestra.bpm.api.processes.entity.ProcessConstants;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.entity.ProcessValidationError;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.utility.json.JsonUtil;
import com.cycrilabs.vuestra.validation.mapper.APIErrorDetailDTO;

import io.quarkus.logging.Log;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskUpdateMerchant extends ServiceTask {
    private final MerchantsService merchantsService;

    @Override
    protected void execute() throws Exception {
        final boolean validateOnly = generalVariableAccessor.isValidateOnly();
        final UUID merchantId = getVariable(ProcessConstants.ENTITY_ID, UUID.class);
        final UpdateMerchantDTO payload =
                generalVariableAccessor.getPayload(UpdateMerchantDTO.class);

        if (validateOnly) {
            final List<APIErrorDetailDTO> validationResult =
                    beanValidationService.validate(payload);
            if (!validationResult.isEmpty()) {
                Log.infof("Validation failed: %s", JsonUtil.toJson(validationResult));
                throw new ProcessValidationError(validationResult);
            }

            final MerchantDTO result = merchantsService.read(merchantId);
            if (result == null) {
                throw new ProcessValidationError(
                        MessageFormat.format("Merchant with ID \"{0}\" not found.", merchantId));
            }
        }

        if (!validateOnly) {
            try {
                merchantsService.update(merchantId, payload);
            } catch (final Exception e) {
                throw new ProcessValidationError(
                        MessageFormat.format("Could not update merchatn: {0}", e.getMessage()));
            }
        }
    }
}
