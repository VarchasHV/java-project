package com.example.expensetracker.ui;

import android.app.DatePickerDialog;
import android.database.sqlite.SQLiteException;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import com.example.expensetracker.R;
import com.example.expensetracker.data.DatabaseHelper;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;
import com.example.expensetracker.util.ExpenseValidator;
import com.example.expensetracker.util.InvalidExpenseException;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Creates a new expense or edits an existing one.
 * Demonstrates Activity event handling and checked-exception handling.
 */
public class AddEditExpenseActivity extends AppCompatActivity {
    public static final String EXTRA_EXPENSE_ID = "com.example.expensetracker.EXTRA_EXPENSE_ID";
    private static final String STATE_SELECTED_DATE = "selected_date";
    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private EditText titleInput;
    private EditText amountInput;
    private Spinner categorySpinner;
    private Button dateButton;
    private DatabaseHelper databaseHelper;
    private long expenseId = -1;
    private String selectedDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_expense);

        databaseHelper = new DatabaseHelper(this);
        titleInput = findViewById(R.id.titleInput);
        amountInput = findViewById(R.id.amountInput);
        categorySpinner = findViewById(R.id.categorySpinner);
        dateButton = findViewById(R.id.dateButton);
        MaterialToolbar toolbar = findViewById(R.id.formToolbar);
        boolean editingExpense = getIntent().hasExtra(EXTRA_EXPENSE_ID);
        toolbar.setTitle(editingExpense ? R.string.edit_expense_title : R.string.add_expense);
        toolbar.setNavigationOnClickListener(view -> finish());
        setupCategorySpinner();

        selectedDate = savedInstanceState == null
                ? formatDate(Calendar.getInstance())
                : savedInstanceState.getString(
                        STATE_SELECTED_DATE,
                        formatDate(Calendar.getInstance())
                );
        if (selectedDate == null) {
            selectedDate = formatDate(Calendar.getInstance());
        }
        dateButton.setText(selectedDate);
        dateButton.setOnClickListener(view -> showDatePicker());
        findViewById(R.id.saveExpenseButton).setOnClickListener(view -> saveExpense());
        findViewById(R.id.cancelExpenseButton).setOnClickListener(view -> finish());

        if (editingExpense) {
            expenseId = getIntent().getLongExtra(EXTRA_EXPENSE_ID, -1);
            loadExpense(savedInstanceState != null);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_SELECTED_DATE, selectedDate);
        super.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        if (databaseHelper != null) {
            databaseHelper.close();
        }
        super.onDestroy();
    }

    private void setupCategorySpinner() {
        ArrayList<String> categoryNames = new ArrayList<>();
        for (Category category : Category.values()) {
            categoryNames.add(category.getDisplayName());
        }

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categoryNames
        );
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        categorySpinner.setAdapter(categoryAdapter);
    }

    private void loadExpense(boolean restoringFormState) {
        try {
            Expense expense = databaseHelper.getById(expenseId);
            if (expense == null) {
                Toast.makeText(this, R.string.expense_not_found, Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            titleInput.setText(expense.getTitle());
            amountInput.setText(String.valueOf(expense.getAmount()));
            categorySpinner.setSelection(expense.getCategory().ordinal());
            if (!restoringFormState) {
                selectedDate = expense.getDate();
                dateButton.setText(selectedDate);
            }
        } catch (SQLiteException exception) {
            Toast.makeText(this, R.string.expense_load_failed, Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void showDatePicker() {
        Calendar calendar = calendarForDate(selectedDate);
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (picker, year, month, dayOfMonth) -> {
                    Calendar chosenDate = Calendar.getInstance();
                    chosenDate.set(year, month, dayOfMonth);
                    selectedDate = formatDate(chosenDate);
                    dateButton.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private Calendar calendarForDate(String dateText) {
        Calendar calendar = Calendar.getInstance();
        DATE_FORMAT.setLenient(false);
        try {
            Date parsedDate = DATE_FORMAT.parse(dateText);
            if (parsedDate != null) {
                calendar.setTime(parsedDate);
            }
        } catch (ParseException exception) {
            Toast.makeText(this, R.string.date_not_selected, Toast.LENGTH_SHORT).show();
        }
        return calendar;
    }

    private String formatDate(Calendar calendar) {
        return DATE_FORMAT.format(calendar.getTime());
    }

    private void saveExpense() {
        final double amount;
        try {
            amount = ExpenseValidator.validate(
                    titleInput.getText().toString(),
                    amountInput.getText().toString(),
                    selectedDate
            );
        } catch (InvalidExpenseException exception) {
            Toast.makeText(this, exception.getMessage(), Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedCategoryPosition = categorySpinner.getSelectedItemPosition();
        if (selectedCategoryPosition < 0 || selectedCategoryPosition >= Category.values().length) {
            Toast.makeText(this, R.string.expense_category_label, Toast.LENGTH_SHORT).show();
            return;
        }
        Category category = Category.values()[selectedCategoryPosition];
        Expense expense = new Expense(
                expenseId > 0 ? expenseId : 0,
                titleInput.getText().toString().trim(),
                amount,
                category,
                selectedDate
        );

        try {
            if (expenseId > 0) {
                if (databaseHelper.update(expense) == 0) {
                    Toast.makeText(this, R.string.expense_not_found, Toast.LENGTH_SHORT).show();
                    return;
                }
            } else if (databaseHelper.add(expense) <= 0) {
                Toast.makeText(this, R.string.expense_save_failed, Toast.LENGTH_SHORT).show();
                return;
            }
            finish();
        } catch (SQLiteException exception) {
            Toast.makeText(this, R.string.expense_save_failed, Toast.LENGTH_SHORT).show();
        }
    }
}
