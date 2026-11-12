package com.cycrilabs.vuestra.attachments.client.rest.attachments.entity;

import com.cycrilabs.vuestra.attachments.api.attachments.entity.AttachmentsFilterRequestDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of an attachment list request ({@link AttachmentsFilterParamDTO}) to
 * the service level filter ({@link AttachmentsFilterRequestDTO}).
 */
public final class AttachmentsFilterParamMapper {
    private AttachmentsFilterParamMapper() {
    }

    /**
     * Maps paging, sorting and all filters to a new {@link AttachmentsFilterRequestDTO}.
     *
     * @param requestParams the query parameters of the attachment list request
     * @return the mapped filter
     */
    public static AttachmentsFilterRequestDTO toFilter(
            final AttachmentsFilterParamDTO requestParams) {
        if (requestParams == null) {
            return AttachmentsFilterRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(AttachmentsFilterRequestDTO.builder(), requestParams)
                .businessModule(requestParams.getBusinessModule())
                .businessType(requestParams.getBusinessType())
                .businessIdentifier(requestParams.getBusinessIdentifier())
                .status(requestParams.getStatus())
                .excludeDeleted(requestParams.isExcludeDeleted())
                .search(requestParams.getSearch())
                .documentType(requestParams.getDocumentType())
                .tag(requestParams.getTag())
                .fileType(requestParams.getFileType())
                .contentHash(requestParams.getContentHash())
                .folderId(requestParams.getFolderId())
                .unfiled(requestParams.isUnfiled())
                .unclassified(requestParams.isUnclassified())
                .build();
    }
}
