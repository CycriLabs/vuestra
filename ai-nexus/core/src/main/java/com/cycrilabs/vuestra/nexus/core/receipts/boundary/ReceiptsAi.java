package com.cycrilabs.vuestra.nexus.core.receipts.boundary;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;

import dev.langchain4j.data.image.Image;
import dev.langchain4j.service.Result;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(modelName = "m-receipts")
public interface ReceiptsAi {
    @UserMessage(value = """
            Parse the given image into a transaction based on the following JSON schema.
            The overall sum of the receipt should be stored in the 'amount' field.
            Each item on the receipt should be stored in the 'items' array.
            Only provide the JSON itself, nothing else. {response_schema}
            """)
    Result<ReceiptDTO> createTransaction(final Image image);
}
