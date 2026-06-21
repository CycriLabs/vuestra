package com.cycrilabs.vuestra.accounting.core.tags.control;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.TagsService;
import com.cycrilabs.vuestra.accounting.api.tags.entity.CreateTagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.tags.entity.UpdateTagDTO;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TagsRepository;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.common.PageRequestDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class TagsServiceImpl implements TagsService {
    private final TagsRepository repository;
    private final TagMapper mapper;

    @Override
    public TagDTO create(final CreateTagDTO payload) {
        final Tag entity = mapper.fromDTO(payload);
        repository.persist(entity);
        return mapper.toDTO(entity);
    }

    public ListDTO<TagDTO> readAll() {
        final List<TagDTO> result = repository.findAll()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(result, Long.valueOf(result.size()));
    }

    public Map<UUID, TagDTO> readAllAsMap() {
        return repository.findAll()
                .map(mapper::toDTO)
                .collect(Collectors.toMap(TagDTO::getId, Function.identity()));
    }

    @Override
    public ListDTO<TagDTO> read(final PageRequestDTO listRequestParam) {
        final List<TagDTO> result =
                repository.find(listRequestParam.getTop(), listRequestParam.getSkip())
                        .map(mapper::toDTO)
                        .toList();
        final Long count = repository.count();
        return new ListDTO<>(result, count);
    }

    @Override
    public TagDTO read(final UUID id) throws DataNotFoundException {
        final Tag entity = repository.findById(id);
        return mapper.toDTO(entity);
    }

    @Override
    public void update(final UUID id, final UpdateTagDTO payload)
            throws DataNotFoundException {
        final Tag entity = repository.findById(id);
        mapper.patchDTO(payload, entity);
    }
}
