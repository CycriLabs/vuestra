package com.cycrilabs.vuestra.comments.client.rest.comments.entity;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.jax.rs.ext.list.ListRequestParamMapper;

/**
 * Maps the query parameters of a comment list request ({@link CommentRequestParamDTO}) to the
 * service level request ({@link CommentRequestDTO}).
 */
public final class CommentRequestParamMapper {
    private CommentRequestParamMapper() {
    }

    /**
     * Maps the paging, sorting and business entity parameters to a new
     * {@link CommentRequestDTO}.
     *
     * @param requestParams the query parameters of the comment list request
     * @return the mapped request
     */
    public static CommentRequestDTO toRequest(final CommentRequestParamDTO requestParams) {
        if (requestParams == null) {
            return CommentRequestDTO.builder().build();
        }
        return ListRequestParamMapper.apply(CommentRequestDTO.builder(), requestParams)
                .businessType(requestParams.getBusinessType())
                .businessIdentifier(requestParams.getBusinessIdentifier())
                .relatedEntityBusinessType(requestParams.getRelatedEntityBusinessType())
                .relatedEntityBusinessIdentifier(requestParams.getRelatedEntityBusinessIdentifier())
                .build();
    }
}
