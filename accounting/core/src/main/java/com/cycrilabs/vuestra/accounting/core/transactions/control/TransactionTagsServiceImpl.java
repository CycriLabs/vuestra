package com.cycrilabs.vuestra.accounting.core.transactions.control;

import java.util.List;
import java.util.UUID;

import jakarta.enterprise.context.RequestScoped;
import jakarta.transaction.Transactional;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.accounting.api.tags.entity.TagDTO;
import com.cycrilabs.vuestra.accounting.api.transactions.boundary.TransactionTagsService;
import com.cycrilabs.vuestra.accounting.api.transactions.entity.AddTagDTO;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TaggablesRepository;
import com.cycrilabs.vuestra.accounting.core.tags.boundary.TagsRepository;
import com.cycrilabs.vuestra.accounting.core.tags.control.TagMapper;
import com.cycrilabs.vuestra.accounting.core.tags.entity.Tag;
import com.cycrilabs.vuestra.accounting.core.tags.entity.TaggableType;
import com.cycrilabs.vuestra.accounting.core.transactions.boundary.TransactionsRepository;
import com.cycrilabs.vuestra.accounting.core.transactions.entity.Transaction;
import com.cycrilabs.vuestra.service.api.common.ListDTO;
import com.cycrilabs.vuestra.service.api.exception.DataNotFoundException;

@RequiredArgsConstructor
@Transactional
@RequestScoped
public class TransactionTagsServiceImpl implements TransactionTagsService {
    private final TransactionsRepository transactionsRepository;
    private final TaggablesRepository repository;
    private final TagsRepository tagRepository;
    private final TagMapper mapper;

    @Override
    public ListDTO<TagDTO> readAll(final UUID transactionId) throws DataNotFoundException {
        final Transaction transaction = transactionsRepository.findById(transactionId);
        final List<TagDTO> data = repository
                .findByTaggableId(transaction.getId(), TaggableType.TRANSACTION)
                .stream()
                .map(mapper::toDTO)
                .toList();
        return new ListDTO<>(data, Long.valueOf(data.size()));
    }

    @Override
    public void add(final UUID transactionId, final AddTagDTO payload)
            throws DataNotFoundException {
        final Transaction transaction = transactionsRepository.findById(transactionId);
        final Tag tag = tagRepository.findById(payload.getTagId());
        repository.persist(transaction.getId(), tag, TaggableType.TRANSACTION);
    }
}
