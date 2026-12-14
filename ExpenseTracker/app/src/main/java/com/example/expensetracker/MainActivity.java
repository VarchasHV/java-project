package com.example.expensetracker;

import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import com.example.expensetracker.data.DatabaseHelper;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.ui.AddEditExpenseActivity;
import com.example.expensetracker.ui.ExpenseAdapter;
import com.example.expensetracker.ui.SummaryActivity;
import com.example.expensetracker.util.ExpenseComparators;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Shows saved expenses, their total, and the expense screen actions.
 * Demonstrates Activity callbacks and Comparator-based list sorting.
 */
public class MainActivity extends AppCompatActivity {
    private static final String STATE_SORT_BY_AMOUNT = "sort_by_amount";

    private DatabaseHelper databaseHelper;
    private ExpenseAdapter expenseAdapter;
    private RecyclerView expensesRecyclerView;
    private TextView totalSpentText;
    private View emptyStateView;
    private MaterialButton sortButton;
    private boolean sortByAmount;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        sortByAmount = savedInstanceState != null
                && savedInstanceState.getBoolean(STATE_SORT_BY_AMOUNT, false);

        databaseHelper = new DatabaseHelper(this);
        expensesRecyclerView = findViewById(R.id.expensesRecyclerView);
        totalSpentText = findViewById(R.id.totalSpentText);
        emptyStateView = findViewById(R.id.emptyStateText);
        sortButton = findViewById(R.id.sortButton);

        expenseAdapter = new ExpenseAdapter(new ExpenseAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Expense expense) {
                Intent intent = new Intent(MainActivity.this, AddEditExpenseActivity.class);
                intent.putExtra(AddEditExpenseActivity.EXTRA_EXPENSE_ID, expense.getId());
                startActivity(intent);
            }

            @Override
            public void onDeleteClick(Expense expense) {
                confirmDelete(expense);
            }
        });

        expensesRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        expensesRecyclerView.setAdapter(expenseAdapter);

        findViewById(R.id.addExpenseButton).setOnClickListener(view ->
                startActivity(new Intent(this, AddEditExpenseActivity.class))
        );
        findViewById(R.id.summaryButton).setOnClickListener(view ->
                startActivity(new Intent(this, SummaryActivity.class))
        );
        sortButton.setOnClickListener(view -> {
            sortByAmount = !sortByAmount;
            updateSortButtonText();
            loadExpenses();
        });
        updateSortButtonText();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putBoolean(STATE_SORT_BY_AMOUNT, sortByAmount);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    private void loadExpenses() {
        try {
            ArrayList<Expense> expenses = databaseHelper.getAll();
            // Apply the selected ordering to the list before showing it.
            if (sortByAmount) {
                Collections.sort(expenses, ExpenseComparators.BY_AMOUNT_DESCENDING);
            } else {
                Collections.sort(expenses, ExpenseComparators.BY_DATE_DESCENDING);
            }
            expenseAdapter.setExpenses(expenses);

            double total = 0;
            for (Expense expense : expenses) {
                total += expense.getAmount();
            }
            totalSpentText.setText(currencyFormat.format(total));

            boolean hasExpenses = !expenses.isEmpty();
            emptyStateView.setVisibility(hasExpenses ? View.GONE : View.VISIBLE);
            expensesRecyclerView.setVisibility(hasExpenses ? View.VISIBLE : View.GONE);
        } catch (SQLiteException exception) {
            Toast.makeText(this, R.string.expense_load_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void updateSortButtonText() {
        sortButton.setText(sortByAmount ? R.string.sort_amount_mode : R.string.sort_date_mode);
    }

    private void confirmDelete(Expense expense) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle(R.string.delete_expense_title)
                .setMessage(getString(R.string.delete_expense_message, expense.getTitle()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> deleteExpense(expense))
                .show();
    }

    private void deleteExpense(Expense expense) {
        try {
            int deletedRows = databaseHelper.delete(expense.getId());
            if (deletedRows == 0) {
                Toast.makeText(this, R.string.expense_no_longer_exists, Toast.LENGTH_SHORT).show();
            }
            loadExpenses();
        } catch (SQLiteException exception) {
            Toast.makeText(this, R.string.expense_delete_failed, Toast.LENGTH_SHORT).show();
        }
    }
}
