package com.cycrilabs.vuestra.orchestrator.core;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

import lombok.RequiredArgsConstructor;

import org.cibseven.bpm.engine.RepositoryService;
import org.cibseven.bpm.quarkus.engine.extension.event.CamundaEngineStartupEvent;

@RequiredArgsConstructor
@ApplicationScoped
public class ResourceDeployment {
    private final RepositoryService repositoryService;

    public void createDeployment(@Observes final CamundaEngineStartupEvent event) {
        repositoryService.createDeployment()
                .addClasspathResource("bpmn-7/accounting/add-entry-tag.bpmn")
                .addClasspathResource("bpmn-7/accounting/add-watchlist-entry.bpmn")
                .addClasspathResource("bpmn-7/accounting/apply-draft-transaction.bpmn")
                .addClasspathResource("bpmn-7/accounting/apply-rule.bpmn")
                .addClasspathResource("bpmn-7/accounting/attach-receipt.bpmn")
                .addClasspathResource("bpmn-7/accounting/confirm-transfer.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-account-transaction.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-account.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-accounts-institution.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-default-transaction-categories.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-receipt-transaction.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-rule.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-security.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-trade.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-transactions-category.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-transactions-merchant.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-transactions-tag.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-transfer.bpmn")
                .addClasspathResource("bpmn-7/accounting/create-valuation.bpmn")
                .addClasspathResource("bpmn-7/accounting/delete-exchange-rate.bpmn")
                .addClasspathResource("bpmn-7/accounting/delete-rule.bpmn")
                .addClasspathResource("bpmn-7/accounting/delete-security.bpmn")
                .addClasspathResource("bpmn-7/accounting/delete-trade.bpmn")
                .addClasspathResource("bpmn-7/accounting/delete-transaction-categories.bpmn")
                .addClasspathResource("bpmn-7/accounting/delete-valuation.bpmn")
                .addClasspathResource("bpmn-7/accounting/discard-draft-transaction.bpmn")
                .addClasspathResource("bpmn-7/accounting/link-transfer.bpmn")
                .addClasspathResource("bpmn-7/accounting/match-transfers.bpmn")
                .addClasspathResource("bpmn-7/accounting/move-transactions-category.bpmn")
                .addClasspathResource("bpmn-7/accounting/reconcile-account.bpmn")
                .addClasspathResource("bpmn-7/accounting/reject-transfer.bpmn")
                .addClasspathResource("bpmn-7/accounting/remove-entry-tag.bpmn")
                .addClasspathResource("bpmn-7/accounting/remove-watchlist-entry.bpmn")
                .addClasspathResource("bpmn-7/accounting/set-exchange-rate.bpmn")
                .addClasspathResource("bpmn-7/accounting/set-security-price.bpmn")
                .addClasspathResource("bpmn-7/accounting/synchronize-exchange-rates.bpmn")
                .addClasspathResource("bpmn-7/accounting/synchronize-security-prices.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-account.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-accounts-institution.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-budget-category.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-budget.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-rule.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-security.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-transaction.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-transactions-category.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-transactions-merchant.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-transactions-tag.bpmn")
                .addClasspathResource("bpmn-7/accounting/update-valuation.bpmn")
                .addClasspathResource("bpmn-7/blog/create-blog-post.bpmn")
                .addClasspathResource("bpmn-7/blog/create-blog-post-comment.bpmn")
                .addClasspathResource("bpmn-7/notes/create-note.bpmn")
                .addClasspathResource("bpmn-7/notes/update-note.bpmn")
                .addClasspathResource("bpmn-7/notes/delete-note.bpmn")
                .addClasspathResource("bpmn-7/notes/create-note-version.bpmn")
                .addClasspathResource("bpmn-7/notes/restore-note-version.bpmn")
                .addClasspathResource("bpmn-7/notes/create-notebook.bpmn")
                .addClasspathResource("bpmn-7/notes/update-notebook.bpmn")
                .addClasspathResource("bpmn-7/notes/delete-notebook.bpmn")
                .addClasspathResource("bpmn-7/persons/create-person.bpmn")
                .addClasspathResource("bpmn-7/projects/create-project.bpmn")
                .addClasspathResource("bpmn-7/projects/update-project.bpmn")
                .addClasspathResource("bpmn-7/projects/delete-project.bpmn")
                .addClasspathResource("bpmn-7/projects/create-issue.bpmn")
                .addClasspathResource("bpmn-7/projects/update-issue.bpmn")
                .addClasspathResource("bpmn-7/projects/delete-issue.bpmn")
                .addClasspathResource("bpmn-7/projects/bulk-delete-issues.bpmn")
                .addClasspathResource("bpmn-7/projects/create-issue-relationship.bpmn")
                .addClasspathResource("bpmn-7/projects/delete-issue-relationship.bpmn")
                .addClasspathResource("bpmn-7/projects/create-issue-comment.bpmn")
                .addClasspathResource("bpmn-7/projects/create-milestone.bpmn")
                .addClasspathResource("bpmn-7/projects/update-milestone.bpmn")
                .addClasspathResource("bpmn-7/projects/delete-milestone.bpmn")
                .addClasspathResource("bpmn-7/projects/create-kanban-board.bpmn")
                .addClasspathResource("bpmn-7/projects/update-kanban-board.bpmn")
                .addClasspathResource("bpmn-7/projects/delete-kanban-board.bpmn")
                .addClasspathResource("bpmn-7/projects/create-project-workflow.bpmn")
                .addClasspathResource("bpmn-7/projects/delete-project-workflow.bpmn")
                .addClasspathResource("bpmn-7/projects/update-project-workflow.bpmn")
                .addClasspathResource("bpmn-7/time-logs/create-time-log.bpmn")
                // No redeployment when process model remains unchanged
                .enableDuplicateFiltering(true)
                .deploy();
    }
}
