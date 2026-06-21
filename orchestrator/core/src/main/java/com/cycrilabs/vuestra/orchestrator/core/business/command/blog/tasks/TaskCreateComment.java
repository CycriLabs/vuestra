package com.cycrilabs.vuestra.orchestrator.core.business.command.blog.tasks;

import jakarta.enterprise.context.Dependent;
import jakarta.inject.Named;

import lombok.RequiredArgsConstructor;

import com.cycrilabs.vuestra.comments.api.comments.boundary.CommentsService;
import com.cycrilabs.vuestra.comments.api.comments.entity.CommentDTO;
import com.cycrilabs.vuestra.comments.api.comments.entity.CreateCommentDTO;
import com.cycrilabs.vuestra.orchestrator.api.shared.entity.BusinessEntity;
import com.cycrilabs.vuestra.orchestrator.core.infrastructure.bpm.task.ServiceTask;
import com.cycrilabs.vuestra.service.api.exception.DuplicateEntityKeyException;

@RequiredArgsConstructor
@Named
@Dependent
public class TaskCreateComment extends ServiceTask {
    private final CommentsService commentsService;

    @Override
    protected void execute() {
        final String slug = generalVariableAccessor.getBusinessKey();
        final BusinessEntity businessEntity = generalVariableAccessor.getBusinessEntityType();
        final CreateCommentDTO payload = generalVariableAccessor.getPayload(CreateCommentDTO.class);
        payload.setBusinessType(businessEntity.name());
        payload.setBusinessIdentifier(slug);
        payload.setCreator(generalVariableAccessor.getCreator());
        try {
            final CommentDTO comment = commentsService.create(payload);
            generalVariableAccessor.setProcessResult(comment);
        } catch (final DuplicateEntityKeyException e) {
            // TODO
        }
    }
}
