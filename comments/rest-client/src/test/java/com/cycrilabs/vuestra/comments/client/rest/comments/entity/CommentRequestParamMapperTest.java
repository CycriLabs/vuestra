package com.cycrilabs.vuestra.comments.client.rest.comments.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;

class CommentRequestParamMapperTest {
    @Test
    void shouldMapBusinessEntitiesAndPaging() {
        final CommentRequestParamDTO params = new CommentRequestParamDTO();
        params.setBusinessType("issue");
        params.setBusinessIdentifier("alpha/AL-1");
        params.setRelatedEntityBusinessType("project");
        params.setRelatedEntityBusinessIdentifier("alpha");
        params.setTop(Integer.valueOf(20));
        params.setSkip(Integer.valueOf(40));

        final CommentRequestDTO request = CommentRequestParamMapper.toRequest(params);

        assertEquals("issue", request.getBusinessType());
        assertEquals("alpha/AL-1", request.getBusinessIdentifier());
        assertEquals("project", request.getRelatedEntityBusinessType());
        assertEquals("alpha", request.getRelatedEntityBusinessIdentifier());
        assertEquals(Integer.valueOf(20), request.getTop());
        assertEquals(Integer.valueOf(40), request.getSkip());
    }

    @Test
    void shouldMapMissingParamsToAnUnfilteredRequest() {
        final CommentRequestDTO request = CommentRequestParamMapper.toRequest(null);

        assertNull(request.getBusinessType());
        assertNull(request.getBusinessIdentifier());
    }
}
