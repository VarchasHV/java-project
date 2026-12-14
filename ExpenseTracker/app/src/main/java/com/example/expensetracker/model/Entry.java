package com.example.expensetracker.model;

/**
 * Holds the common information for a tracked entry.
 * Demonstrates encapsulation and abstraction through private fields and an abstract method.
 */
public abstract class Entry {
    private long id;
    private String title;
    private double amount;
    private String date;

    protected Entry(long id, String title, double amount, String date) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public abstract String getTypeLabel();
}
