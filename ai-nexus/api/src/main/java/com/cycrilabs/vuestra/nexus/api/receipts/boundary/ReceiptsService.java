package com.cycrilabs.vuestra.nexus.api.receipts.boundary;

import java.io.IOException;
import java.io.InputStream;

import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;

public interface ReceiptsService {
    ReceiptDTO parse(InputStream receipt) throws IOException;
}
