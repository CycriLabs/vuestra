package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.nexus.core.infrastructure.cache.boundary.CacheItemsRepository;
import com.cycrilabs.vuestra.nexus.core.infrastructure.cache.entity.CacheItem;
import com.cycrilabs.vuestra.nexus.core.receipts.boundary.ReceiptsAi;
import com.cycrilabs.vuestra.nexus.api.receipts.boundary.ReceiptsService;
import com.cycrilabs.vuestra.nexus.api.receipts.entity.ReceiptDTO;
import com.cycrilabs.vuestra.utility.json.JsonUtil;

import dev.langchain4j.data.image.Image;
import dev.langchain4j.data.message.ImageContent;

@RequiredArgsConstructor
@RequestScoped
public class ReceiptsServiceImpl implements ReceiptsService {
    private final CacheItemsRepository cacheItemsRepository;
    private final ReceiptsAi service;

    @RolesAllowed("ai-nexus.receipts.parse")
    @Override
    @Transactional
    public ReceiptDTO parse(final InputStream receipt)
            throws IOException, IllegalArgumentException {
        final String encodedString = ImageUtil.toBase64(receipt);
        final String checksum = ImageUtil.calculateChecksum(encodedString);
        final CacheItem cacheItem = cacheItemsRepository.findByChecksum(checksum);
        if (cacheItem != null) {
            return JsonUtil.fromJson(new String(cacheItem.getData(), StandardCharsets.UTF_8),
                    ReceiptDTO.class);
        }

        final Image image = ImageContent.from(encodedString, "image/jpeg")
                .image();
        final ReceiptDTO content = service.createTransaction(image).content();

        final CacheItem newCacheItem = new CacheItem();
        newCacheItem.setChecksum(checksum);
        newCacheItem.setData(JsonUtil.toJson(content).getBytes(StandardCharsets.UTF_8));
        cacheItemsRepository.persist(newCacheItem);

        return content;
    }
}
