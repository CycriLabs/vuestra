package com.cycrilabs.vuestra.blog.api.posts.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreatePostDTO {
    @NotBlank
    private String title;
    private String imageUrl;
    @NotBlank
    private String content;
    @NotNull
    private String creator;
}
