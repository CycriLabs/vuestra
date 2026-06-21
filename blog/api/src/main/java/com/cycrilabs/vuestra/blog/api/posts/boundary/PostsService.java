package com.cycrilabs.vuestra.blog.api.posts.boundary;

import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

public interface PostsService {
    PostDTO create(CreatePostDTO post) throws DuplicateEntityKeyException;

    ListDTO<PostDTO> read(PageRequestDTO requestDTO);

    PostDTO read(String slug) throws DataNotFoundException;
}
