package com.cycrilabs.vuestra.nexus.api.receipts.boundary;

import java.io.IOException;
import java.io.InputStream;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;

public interface ReceiptsService {
    /**
     * Reads the data of a receipt from its image.
     *
     * @throws com.cycrilabs.vuestra.nexus.api.receipts.entity.InvalidReceiptException
     *         if the content is no readable image or the image is too large
     */
    ReceiptDTO parse(InputStream receipt) throws IOException;
}
