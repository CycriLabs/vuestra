package com.cycrilabs.vuestra.nexus.core.receipts.control;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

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

    @Override
    @Transactional
    public ReceiptDTO parse(final InputStream receipt) throws IOException {
        final byte[] fileContent = receipt.readAllBytes();
        // based on the uploaded file, so that the same file is neither scaled nor parsed again
        final String checksum =
                ImageUtil.calculateChecksum(Base64.getEncoder().encodeToString(fileContent));
        final CacheItem cacheItem = cacheItemsRepository.findByChecksum(checksum);
        if (cacheItem != null) {
            return JsonUtil.fromJson(new String(cacheItem.getData(), StandardCharsets.UTF_8),
                    ReceiptDTO.class);
        }

        final ModelImage modelImage = ImageUtil.toModelImage(fileContent);
        final Image image = ImageContent.from(
                Base64.getEncoder().encodeToString(modelImage.content()), modelImage.mimeType())
                .image();
        final ReceiptDTO content = service.createTransaction(image).content();

        final CacheItem newCacheItem = new CacheItem();
        newCacheItem.setChecksum(checksum);
        newCacheItem.setData(JsonUtil.toJson(content).getBytes(StandardCharsets.UTF_8));
        cacheItemsRepository.persist(newCacheItem);

        return content;
    }
}
