package com.cycrilabs.vuestra.orchestrator.core.business.command.accounting.entity;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AccountingProcessConstants {
    public static final String ACCOUNT_ID = "accountId";
    public static final String TRANSACTION_ID = "transactionId";
    public static final String RECEIPT_ATTACHMENT_ID = "receiptAttachmentId";
    public static final String CREATE_ACCOUNT_TRANSACTION = "createAccountTransaction";
    public static final String UPDATE_ATTACHMENT_STATUS = "updateAttachmentStatus";
    public static final String BUDGET_MONTH = "budgetMonth";
    public static final String CATEGORY_ID = "categoryId";
    public static final String TAG_ID = "tagId";
}

