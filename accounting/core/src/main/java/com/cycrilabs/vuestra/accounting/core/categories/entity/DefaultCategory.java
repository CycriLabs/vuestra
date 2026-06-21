package com.cycrilabs.vuestra.accounting.core.categories.entity;

import lombok.Getter;

@Getter
public enum DefaultCategory {
    INCOME("income", "Income", "#e99537", "attach_money", "income"),
    LOAN_PAYMENTS("loan_payments", "Loan Payments", "#6471eb", "credit_card", "expense"),
    FEES("fees", "Fees", "#6471eb", "credit_card", "expense"),
    ENTERTAINMENT("entertainment", "Entertainment", "#df4e92", "theater_comedy", "expense"),
    FOOD_AND_DRINK("food_and_drink", "Food & Drink", "#eb5429", "fork_spoon", "expense"),
    SHOPPING("shopping", "Shopping", "#e99537", "shopping_cart", "expense"),
    HOME_IMPROVEMENT("home", "Home Improvement", "#6471eb", "house", "expense"),
    HEALTHCARE("healthcare", "Healthcare", "#4da568", "pill", "expense"),
    PERSONAL_CARE("personal_care", "Personal Care", "#4da568", "pill", "expense"),
    SERVICES("services", "Services", "#4da568", "trip", "expense"),
    GIFTS_AND_DONATIONS("gifts_and_donations", "Gifts & Donations", "#61c9ea", "volunteer_activism",
            "expense"),
    TRANSPORTATION("transportation", "Transportation", "#df4e92", "airport_shuttle", "expense"),
    TRAVEL("travel", "Travel", "#df4e92", "travel", "expense"),
    RENT_AND_UTILITIES("rent_and_utilities", "Rent & Utilities", "#db5a54", "lightbulb", "expense");

    private final String key;
    private final String displayName;
    private final String color;
    private final String icon;
    private final String classification;

    DefaultCategory(final String key, final String displayName, final String color,
            final String icon, final String classification) {
        this.key = key;
        this.displayName = displayName;
        this.color = color;
        this.icon = icon;
        this.classification = classification;
    }
}
