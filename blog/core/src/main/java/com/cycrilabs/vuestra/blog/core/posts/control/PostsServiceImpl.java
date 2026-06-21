package com.cycrilabs.vuestra.blog.core.posts.control;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.blog.api.posts.boundary.PostsService;
import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.blog.core.posts.boundary.PostsRepository;
import com.cycrilabs.vuestra.blog.core.posts.entity.Post;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;
import com.cycrilabs.vuestra.utility.strings.Slugifier;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class PostsServiceImpl implements PostsService {
    private final PostsRepository repository;
    private final PostMapper mapper;

    @Override
    public PostDTO create(final CreatePostDTO post) throws DuplicateEntityKeyException {
        final String slug = Slugifier.slugify(post.getTitle(), LocalDateTime.now());
        final Post existingEntity = repository.findBySlug(slug);
        if (existingEntity != null) {
            throw new DuplicateEntityKeyException("Post", slug);
        }
        final Post entity = mapper.fromDTO(post);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    @Override
    public ListDTO<PostDTO> read(final PageRequestDTO listRequestParam) {
        final List<PostDTO> entities =
                repository.findAll(listRequestParam.getSkip(), listRequestParam.getTop())
                        .map(mapper::toDTO)
                        .toList();
        final Long entitiesCount = repository.count();
        return new ListDTO<>(entities, entitiesCount);
    }

    @Override
    public PostDTO read(final String slug) throws DataNotFoundException {
        final Post entity = repository.findBySlug(slug);
        if (entity == null) {
            throw new DataNotFoundException("Post", slug);
        }
        return mapper.toDTO(entity);
    }
}
