package com.example.expensetracker.ui;

import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import com.example.expensetracker.R;
import com.example.expensetracker.data.DatabaseHelper;
import com.example.expensetracker.model.Category;

import java.text.NumberFormat;
import java.util.HashMap;

/**
 * Shows spending totals for every category and the grand total.
 * Demonstrates using a HashMap to organize category totals.
 */
public class SummaryActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private TextView grandTotalAmount;
    private LinearLayout categoryRows;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);
        databaseHelper = new DatabaseHelper(this);
        grandTotalAmount = findViewById(R.id.grandTotalAmount);
        categoryRows = findViewById(R.id.categoryRows);
        MaterialToolbar toolbar = findViewById(R.id.summaryToolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadSummary();
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    private void loadSummary() {
        try {
            HashMap<String, Double> categoryTotals = databaseHelper.getTotalsByCategory();
            double grandTotal = 0;
            for (double categoryTotal : categoryTotals.values()) {
                grandTotal += categoryTotal;
            }

            grandTotalAmount.setText(currencyFormat.format(grandTotal));
            categoryRows.removeAllViews();
            for (Category category : Category.values()) {
                String categoryName = category.getDisplayName();
                Double savedTotal = categoryTotals.get(categoryName);
                // Include categories with no expenses so the summary always shows all six.
                double categoryTotal = savedTotal == null ? 0.0 : savedTotal;

                View categoryRow = LayoutInflater.from(this).inflate(
                        R.layout.item_category_summary,
                        categoryRows,
                        false
                );
                TextView categoryNameText = categoryRow.findViewById(R.id.categoryNameText);
                TextView categoryAmountText = categoryRow.findViewById(R.id.categoryAmountText);
                LinearProgressIndicator progressIndicator =
                        categoryRow.findViewById(R.id.categoryProgress);

                categoryNameText.setText(categoryName);
                categoryAmountText.setText(currencyFormat.format(categoryTotal));
                int share = grandTotal == 0
                        ? 0
                        : (int) Math.round(categoryTotal / grandTotal * 100);
                progressIndicator.setProgressCompat(Math.min(share, 100), false);
                if (categoryTotal == 0) {
                    categoryRow.setAlpha(0.55f);
                }
                categoryRows.addView(categoryRow);
            }
        } catch (SQLiteException exception) {
            grandTotalAmount.setText(R.string.summary_load_failed);
            categoryRows.removeAllViews();
            Toast.makeText(this, R.string.summary_load_failed, Toast.LENGTH_SHORT).show();
        }
    }
}
