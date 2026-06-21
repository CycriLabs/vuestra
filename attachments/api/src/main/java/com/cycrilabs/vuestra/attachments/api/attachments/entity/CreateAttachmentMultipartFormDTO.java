package com.cycrilabs.vuestra.attachments.api.attachments.entity;

import java.io.InputStream;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateAttachmentMultipartFormDTO {
    private InputStream attachment;
    private CreateAttachmentDTO payload;
}
