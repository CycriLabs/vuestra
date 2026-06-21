package com.cycrilabs.vuestra.orchestrator.core.business.query.blog.boundary;

import jakarta.enterprise.context.RequestScoped;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsService;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentRequestDTO;
import com.cycrilabs.vuestra.orchestrator.api.business.query.blog.boundary.PostCommentsQueryService;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RequestScoped
public class PostCommentsQueryServiceImpl implements PostCommentsQueryService {
    private final PostsService postsService;
    private final CommentsService commentsService;

    @Override
    public ListDTO<CommentDTO> read(final String slug, final CommentRequestDTO listRequestParamDTO) throws DataNotFoundException {
        final PostDTO post = postsService.read(slug);
        listRequestParamDTO.setBusinessType(BusinessEntity.POST.name());
        listRequestParamDTO.setBusinessIdentifier(post.getSlug());
        return commentsService.read(listRequestParamDTO);
    }
}
