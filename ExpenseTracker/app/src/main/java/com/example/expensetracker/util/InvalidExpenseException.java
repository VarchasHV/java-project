package com.example.expensetracker.util;

/**
 * Reports user input that cannot be saved as an expense.
 * Demonstrates a custom checked exception.
 */
public class InvalidExpenseException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidExpenseException(String message) {
        super(message);
    }
}
