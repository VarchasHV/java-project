package com.example.expensetracker.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;

import java.util.ArrayList;
import java.util.HashMap;

/**
 * Creates and accesses the local expenses database.
 * Demonstrates inheritance from SQLiteOpenHelper and implementation of ExpenseRepository.
 */
public class DatabaseHelper extends SQLiteOpenHelper implements ExpenseRepository {
    private static final String DATABASE_NAME = "expenses.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_EXPENSES = "expenses";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_CATEGORY = "category";
    private static final String COLUMN_DATE = "date";

    private static final String CREATE_EXPENSES_TABLE =
            "CREATE TABLE " + TABLE_EXPENSES + " ("
                    + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COLUMN_TITLE + " TEXT NOT NULL, "
                    + COLUMN_AMOUNT + " REAL NOT NULL, "
                    + COLUMN_CATEGORY + " TEXT NOT NULL, "
                    + COLUMN_DATE + " TEXT NOT NULL)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase database) {
        database.execSQL(CREATE_EXPENSES_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase database, int oldVersion, int newVersion) {
        database.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        onCreate(database);
    }

    @Override
    public long add(Expense expense) {
        SQLiteDatabase database = getWritableDatabase();
        return database.insertOrThrow(TABLE_EXPENSES, null, toContentValues(expense));
    }

    @Override
    public int update(Expense expense) {
        SQLiteDatabase database = getWritableDatabase();
        return database.update(
                TABLE_EXPENSES,
                toContentValues(expense),
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(expense.getId())}
        );
    }

    @Override
    public int delete(long expenseId) {
        SQLiteDatabase database = getWritableDatabase();
        return database.delete(
                TABLE_EXPENSES,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(expenseId)}
        );
    }

    @Override
    public ArrayList<Expense> getAll() {
        ArrayList<Expense> expenses = new ArrayList<>();
        SQLiteDatabase database = getReadableDatabase();

        try (Cursor cursor = database.query(
                TABLE_EXPENSES,
                null,
                null,
                null,
                null,
                null,
                COLUMN_DATE + " DESC, " + COLUMN_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                expenses.add(readExpense(cursor));
            }
        }
        return expenses;
    }

    @Override
    public Expense getById(long expenseId) {
        SQLiteDatabase database = getReadableDatabase();

        try (Cursor cursor = database.query(
                TABLE_EXPENSES,
                null,
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(expenseId)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return readExpense(cursor);
            }
        }
        return null;
    }

    @Override
    public HashMap<String, Double> getTotalsByCategory() {
        HashMap<String, Double> totals = new HashMap<>();
        SQLiteDatabase database = getReadableDatabase();
        String[] columns = {COLUMN_CATEGORY, "SUM(" + COLUMN_AMOUNT + ") AS total"};

        try (Cursor cursor = database.query(
                TABLE_EXPENSES,
                columns,
                null,
                null,
                COLUMN_CATEGORY,
                null,
                null
        )) {
            while (cursor.moveToNext()) {
                String categoryName = cursor.getString(0);
                String displayName = Category.valueOf(categoryName).getDisplayName();
                totals.put(displayName, cursor.getDouble(1));
            }
        }
        return totals;
    }

    private ContentValues toContentValues(Expense expense) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, expense.getTitle());
        values.put(COLUMN_AMOUNT, expense.getAmount());
        values.put(COLUMN_CATEGORY, expense.getCategory().name());
        values.put(COLUMN_DATE, expense.getDate());
        return values;
    }

    private Expense readExpense(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ID));
        String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT));
        Category category = Category.valueOf(
                cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORY))
        );
        String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE));
        return new Expense(id, title, amount, category, date);
    }
}
