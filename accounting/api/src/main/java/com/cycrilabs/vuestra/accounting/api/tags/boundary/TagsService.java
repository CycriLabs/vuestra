package com.cycrilabs.vuestra.accounting.api.tags.boundary;

import java.util.UUID;

import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

public interface TagsService {
    TagDTO create(CreateTagDTO payload);

    ListDTO<TagDTO> read(PageRequestDTO build);

    TagDTO read(UUID id) throws DataNotFoundException;

    void update(UUID id, UpdateTagDTO payload) throws DataNotFoundException;
}

