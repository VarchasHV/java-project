package com.example.expensetracker.data;

import com.example.expensetracker.model.Expense;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Defines the storage operations available for expenses.
 * Demonstrates an interface that separates data access from its implementation.
 */
public interface ExpenseRepository {
    long add(Expense expense);

    int update(Expense expense);

    int delete(long expenseId);

    ArrayList<Expense> getAll();

    Expense getById(long expenseId);

    HashMap<String, Double> getTotalsByCategory();
}
