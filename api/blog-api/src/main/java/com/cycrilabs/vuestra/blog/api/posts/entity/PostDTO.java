package com.cycrilabs.vuestra.blog.api.posts.entity;

import lombok.Getter;
import lombok.Setter;

import com.cycrilabs.vuestra.jax.rs.ext.base.BaseDTO;

@Getter
@Setter
public class PostDTO extends BaseDTO {
    private String title;
    private String slug;
    private String imageUrl;
    private String content;
}
