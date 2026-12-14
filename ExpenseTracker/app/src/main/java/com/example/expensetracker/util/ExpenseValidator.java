package com.example.expensetracker.util;

/**
 * Checks the required text fields before an expense is saved.
 * Demonstrates throwing and handling a custom checked exception.
 */
public final class ExpenseValidator {

    private ExpenseValidator() {
    }

    /**
     * Validates required fields and returns the parsed positive amount.
     *
     * @throws InvalidExpenseException when the title, amount, or date is invalid
     */
    public static double validate(String title, String amountText, String date)
            throws InvalidExpenseException {
        if (title == null || title.trim().isEmpty()) {
            throw new InvalidExpenseException("Enter an expense title.");
        }

        if (date == null || date.trim().isEmpty()) {
            throw new InvalidExpenseException("Choose an expense date.");
        }

        if (amountText == null || amountText.trim().isEmpty()) {
            throw new InvalidExpenseException("Enter an amount greater than zero.");
        }

        final double amount;
        try {
            amount = Double.parseDouble(amountText.trim());
        } catch (NumberFormatException exception) {
            throw new InvalidExpenseException("Enter a valid amount.");
        }

        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidExpenseException("Enter an amount greater than zero.");
        }

        return amount;
    }
}
