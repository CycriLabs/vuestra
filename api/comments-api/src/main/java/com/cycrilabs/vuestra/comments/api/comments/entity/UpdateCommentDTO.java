package com.cycrilabs.vuestra.comments.api.comments.entity;

import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.Setter;

import org.hibernate.validator.constraints.Length;

@Getter
@Setter
public class UpdateCommentDTO {
    @NotBlank
    @Length(max = Constants.MAX_CONTENT_LENGTH)
    private String content;
    private Status status;
}
