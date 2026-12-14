package com.example.expensetracker.model;

/**
 * Represents one personal expense with a category.
 * Demonstrates inheritance, constructor overloading, and method overriding.
 */
public class Expense extends Entry {
    private Category category;

    public Expense(String title, double amount, Category category, String date) {
        this(0, title, amount, category, date);
    }

    public Expense(long id, String title, double amount, Category category, String date) {
        super(id, title, amount, date);
        this.category = category;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    @Override
    public String getTypeLabel() {
        return "Expense";
    }

    @Override
    public String toString() {
        return getTitle() + " - " + getAmount() + " (" + category.getDisplayName() + ")";
    }
}
