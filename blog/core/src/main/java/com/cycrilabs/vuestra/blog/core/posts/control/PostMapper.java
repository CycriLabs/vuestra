package com.cycrilabs.vuestra.blog.core.posts.control;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mappings;

import com.cycrilabs.vuestra.blog.api.posts.entity.CreatePostDTO;
import com.cycrilabs.vuestra.blog.api.posts.entity.PostDTO;
import com.cycrilabs.vuestra.blog.core.posts.entity.Post;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA_CDI)
public interface PostMapper {
    @BeanMapping(ignoreUnmappedSourceProperties = { "id" })
    PostDTO toDTO(final Post entity);

    @Mappings(value = {
            @Mapping(target = "id", ignore = true),
            @Mapping(target = "slug", ignore = true),
            @Mapping(target = "created", ignore = true),
            @Mapping(target = "updated", ignore = true)
    })
    Post fromDTO(final CreatePostDTO dto);
}
