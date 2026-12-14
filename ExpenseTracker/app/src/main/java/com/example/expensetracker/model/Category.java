package com.example.expensetracker.model;

/**
 * Lists the categories available for an expense.
 * Demonstrates an enum with a readable display value.
 */
public enum Category {
    FOOD("Food"),
    TRAVEL("Travel"),
    STUDY("Study"),
    ENTERTAINMENT("Entertainment"),
    BILLS("Bills"),
    OTHER("Other");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
