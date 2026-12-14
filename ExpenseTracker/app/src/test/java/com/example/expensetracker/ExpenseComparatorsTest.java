package com.example.expensetracker;

import static org.junit.Assert.assertTrue;

import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.util.ExpenseComparators;

import org.junit.Test;

/**
 * Checks the expense orderings used by the main list.
 * Demonstrates testing of Comparator behavior.
 */
public class ExpenseComparatorsTest {

    @Test
    public void dateComparatorPlacesNewestExpenseFirst() {
        Expense older = expense(1, 5.0, "2026-12-10");
        Expense newer = expense(2, 1.0, "2026-12-12");

        assertTrue(ExpenseComparators.BY_DATE_DESCENDING.compare(newer, older) < 0);
    }

    @Test
    public void amountComparatorPlacesLargerExpenseFirst() {
        Expense smaller = expense(1, 5.0, "2026-12-12");
        Expense larger = expense(2, 10.0, "2026-12-10");

        assertTrue(ExpenseComparators.BY_AMOUNT_DESCENDING.compare(larger, smaller) < 0);
    }

    private Expense expense(long id, double amount, String date) {
        return new Expense(id, "Test", amount, Category.OTHER, date);
    }
}
