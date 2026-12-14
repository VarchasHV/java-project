package com.example.expensetracker.util;

import com.example.expensetracker.model.Expense;

import java.util.Comparator;

/**
 * Provides the two expense orderings used by the main list.
 * Demonstrates implementing sorting behavior with Comparator objects.
 */
public final class ExpenseComparators {
    public static final Comparator<Expense> BY_DATE_DESCENDING =
            new DateDescendingComparator();
    public static final Comparator<Expense> BY_AMOUNT_DESCENDING =
            new AmountDescendingComparator();

    private ExpenseComparators() {
    }

    /**
     * Orders expenses by ISO date, then by database id, both newest first.
     * Demonstrates a named class implementing Comparator.
     */
    public static class DateDescendingComparator implements Comparator<Expense> {
        @Override
        public int compare(Expense first, Expense second) {
            int dateResult = second.getDate().compareTo(first.getDate());
            if (dateResult != 0) {
                return dateResult;
            }
            return Long.compare(second.getId(), first.getId());
        }
    }

    /**
     * Orders expenses by amount, then uses date order to break ties.
     * Demonstrates a second implementation of Comparator.
     */
    public static class AmountDescendingComparator implements Comparator<Expense> {
        @Override
        public int compare(Expense first, Expense second) {
            int amountResult = Double.compare(second.getAmount(), first.getAmount());
            if (amountResult != 0) {
                return amountResult;
            }
            return BY_DATE_DESCENDING.compare(first, second);
        }
    }
}
