package com.cycrilabs.vuestra.accounting.core.categories.entity;

import lombok.Getter;

import com.cycrilabs.vuestra.accounting.api.categories.entity.CategoryClassification;

@Getter
public enum DefaultCategory {
    INCOME("income", "Income", "#e99537", "attach_money",
            CategoryClassification.INCOME),
    LOAN_PAYMENTS("loan_payments", "Loan Payments", "#6471eb", "credit_card",
            CategoryClassification.EXPENSE),
    FEES("fees", "Fees", "#6471eb", "credit_card",
            CategoryClassification.EXPENSE),
    ENTERTAINMENT("entertainment", "Entertainment", "#df4e92", "theater_comedy",
            CategoryClassification.EXPENSE),
    FOOD_AND_DRINK("food_and_drink", "Food & Drink", "#eb5429", "fork_spoon",
            CategoryClassification.EXPENSE),
    SHOPPING("shopping", "Shopping", "#e99537", "shopping_cart",
            CategoryClassification.EXPENSE),
    HOME_IMPROVEMENT("home", "Home Improvement", "#6471eb", "house",
            CategoryClassification.EXPENSE),
    HEALTHCARE("healthcare", "Healthcare", "#4da568", "pill",
            CategoryClassification.EXPENSE),
    PERSONAL_CARE("personal_care", "Personal Care", "#4da568", "pill",
            CategoryClassification.EXPENSE),
    SERVICES("services", "Services", "#4da568", "trip",
            CategoryClassification.EXPENSE),
    GIFTS_AND_DONATIONS("gifts_and_donations", "Gifts & Donations", "#61c9ea", "volunteer_activism",
            CategoryClassification.EXPENSE),
    TRANSPORTATION("transportation", "Transportation", "#df4e92", "airport_shuttle",
            CategoryClassification.EXPENSE),
    TRAVEL("travel", "Travel", "#df4e92", "travel",
            CategoryClassification.EXPENSE),
    RENT_AND_UTILITIES("rent_and_utilities", "Rent & Utilities", "#db5a54", "lightbulb",
            CategoryClassification.EXPENSE);

    private final String key;
    private final String displayName;
    private final String color;
    private final String icon;
    private final CategoryClassification classification;

    DefaultCategory(final String key, final String displayName, final String color,
            final String icon, final CategoryClassification classification) {
        this.key = key;
        this.displayName = displayName;
        this.color = color;
        this.icon = icon;
        this.classification = classification;
    }
}
