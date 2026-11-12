package com.cycrilabs.vuestra.attachments.client.rest.attachments.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentStatus;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.attachments.api.attachments.entity.DocumentType;
import com.cycrilabs.vuestra.jax.rs.ext.list.SortQueryParamDTO;
import com.cycrilabs.vuestra.service.api.common.SortOrder;

class AttachmentsFilterParamMapperTest {
    @Test
    void shouldMapAllFilters() {
        final UUID folderId = UUID.randomUUID();
        final AttachmentsFilterParamDTO params = new AttachmentsFilterParamDTO();
        params.setBusinessModule("PROJECTS");
        params.setBusinessType("ISSUE");
        params.setBusinessIdentifier("ISSUE-1");
        params.setStatus(AttachmentStatus.PUBLISHED);
        params.setExcludeDeleted(true);
        params.setSearch("contract");
        params.setDocumentType(DocumentType.CONTRACT);
        params.setTag("legal");
        params.setFileType("application/pdf");
        params.setContentHash("abc123");
        params.setFolderId(folderId);
        params.setUnfiled(true);
        params.setUnclassified(true);

        final AttachmentsFilterRequestDTO filter = AttachmentsFilterParamMapper.toFilter(params);

        assertEquals("PROJECTS", filter.getBusinessModule());
        assertEquals("ISSUE", filter.getBusinessType());
        assertEquals("ISSUE-1", filter.getBusinessIdentifier());
        assertEquals(AttachmentStatus.PUBLISHED, filter.getStatus());
        assertTrue(filter.isExcludeDeleted());
        assertEquals("contract", filter.getSearch());
        assertEquals(DocumentType.CONTRACT, filter.getDocumentType());
        assertEquals("legal", filter.getTag());
        assertEquals("application/pdf", filter.getFileType());
        assertEquals("abc123", filter.getContentHash());
        assertEquals(folderId, filter.getFolderId());
        assertTrue(filter.isUnfiled());
        assertTrue(filter.isUnclassified());
        assertNull(filter.getOwningModule());
    }

    @Test
    void shouldMapPagingAndSorting() {
        final AttachmentsFilterParamDTO params = new AttachmentsFilterParamDTO();
        params.setTop(Integer.valueOf(30));
        params.setSkip(Integer.valueOf(60));
        params.setSort(List.of(SortQueryParamDTO.fromString("created,asc")));

        final AttachmentsFilterRequestDTO filter = AttachmentsFilterParamMapper.toFilter(params);

        assertEquals(Integer.valueOf(30), filter.getTop());
        assertEquals(Integer.valueOf(60), filter.getSkip());
        assertEquals("created", filter.getSort().get(0).getField());
        assertEquals(SortOrder.ASC, filter.getSort().get(0).getOrder());
    }

    @Test
    void shouldMapMissingParamsToAnUnfilteredRequest() {
        final AttachmentsFilterRequestDTO filter = AttachmentsFilterParamMapper.toFilter(null);

        assertNull(filter.getBusinessModule());
        assertNull(filter.getFolderId());
        assertFalse(filter.isExcludeDeleted());
        assertFalse(filter.isUnfiled());
    }
}
