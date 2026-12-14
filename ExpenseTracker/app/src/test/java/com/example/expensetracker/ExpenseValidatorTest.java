package com.example.expensetracker;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.example.expensetracker.util.ExpenseValidator;
import com.example.expensetracker.util.InvalidExpenseException;

import org.junit.Test;

/**
 * Checks the expense validation rules.
 * Demonstrates unit testing of a utility class and checked exceptions.
 */
public class ExpenseValidatorTest {

    @Test
    public void validExpenseReturnsParsedAmount() throws InvalidExpenseException {
        assertEquals(12.5, ExpenseValidator.validate("Lunch", "12.50", "2026-12-13"), 0.001);
    }

    @Test
    public void emptyTitleIsRejected() {
        assertInvalidExpense("", "12.50", "2026-12-13");
    }

    @Test
    public void nonPositiveOrInvalidAmountIsRejected() {
        assertInvalidExpense("Lunch", "0", "2026-12-13");
        assertInvalidExpense("Lunch", "not a number", "2026-12-13");
    }

    @Test
    public void missingDateIsRejected() {
        assertInvalidExpense("Lunch", "12.50", " ");
    }

    private void assertInvalidExpense(String title, String amount, String date) {
        try {
            ExpenseValidator.validate(title, amount, date);
            fail("Expected InvalidExpenseException");
        } catch (InvalidExpenseException expected) {
            // The validation failure is the expected result for these inputs.
        }
    }
}
