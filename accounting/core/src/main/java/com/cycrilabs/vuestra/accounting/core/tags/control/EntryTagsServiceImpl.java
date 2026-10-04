package com.cycrilabs.vuestra.accounting.core.tags.control;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.boundary.EntryTagsService;
import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.accounting.core.entries.boundary.EntriesRepository;
import com.cycrilabs.vuestra.accounting.core.entries.entity.Entry;
import com.cycrilabs.vuestra.accounting.core.investments.entity.Trade;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TaggablesRepository;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TagsRepository;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.accounting.core.tags.entity.TaggableType;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.accounting.core.valuations.entity.Valuation;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class EntryTagsServiceImpl implements EntryTagsService {
    private final EntriesRepository entriesRepository;
    private final TaggablesRepository repository;
    private final TagsRepository tagsRepository;
    private final TagMapper mapper;

    @Override
    public ListDTO<TagDTO> read(final UUID entryId) throws DataNotFoundException {
        final Entry entry = entriesRepository.findById(entryId);
        final List<TagDTO> data = repository.findByTaggableId(entry.getId(), typeOf(entry))
                .stream()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public void add(final UUID entryId, final AddTagDTO payload) throws DataNotFoundException {
        addAll(entriesRepository.findById(entryId), List.of(payload.getTagId()));
    }

    @Override
    public void remove(final UUID entryId, final UUID tagId) throws DataNotFoundException {
        final Entry entry = entriesRepository.findById(entryId);
        repository.remove(entry.getId(), tagId, typeOf(entry));
    }

    /**
     * Adds the tags to the entry; tags the entry already has are skipped.
     *
     * @throws DataNotFoundException if a tag does not exist
     */
    public void addAll(final Entry entry, final Collection<UUID> tagIds)
            throws DataNotFoundException {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        final String type = typeOf(entry);
        final List<UUID> existing = repository.findByTaggableId(entry.getId(), type)
                .stream()
                .map(Tag::getId)
                .toList();
        for (final UUID tagId : tagIds) {
            if (!existing.contains(tagId)) {
                repository.persist(entry.getId(), tagsRepository.findById(tagId), type);
            }
        }
    }

    /**
     * Removes all tags of the entry, e.g. before it is deleted.
     */
    public void removeAll(final Entry entry) {
        repository.removeAll(entry.getId(), typeOf(entry));
    }

    static String typeOf(final Entry entry) {
        return switch (entry) {
            case final Transaction ignored -> TaggableType.TRANSACTION;
            case final Trade ignored -> TaggableType.TRADE;
            case final Valuation ignored -> TaggableType.VALUATION;
            default -> throw new IllegalArgumentException(
                    "Unsupported entry type: " + entry.getClass().getName());
        };
    }
}
