package com.example.expensetracker.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.expensetracker.R;
import com.example.expensetracker.model.Category;
import com.example.expensetracker.model.Expense;

import java.text.NumberFormat;
import java.util.ArrayList;

/**
 * Displays expense objects in the main RecyclerView.
 * Demonstrates generics, an inner ViewHolder, and interface-based callbacks.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {
    private final ArrayList<Expense> expenses = new ArrayList<>();
    private final OnItemClickListener listener;
    private final NumberFormat currencyFormat = NumberFormat.getCurrencyInstance();

    public ExpenseAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setExpenses(ArrayList<Expense> updatedExpenses) {
        expenses.clear();
        expenses.addAll(updatedExpenses);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View rowView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(rowView);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenses.get(position);
        int categoryBackgroundColor = getCategoryBackgroundColor(expense.getCategory());
        int categoryTextColor = getCategoryTextColor(expense.getCategory());
        android.content.Context context = holder.itemView.getContext();

        holder.titleText.setText(expense.getTitle());
        holder.dateText.setText(expense.getDate());
        holder.categoryText.setText(expense.getCategory().getDisplayName());
        holder.categoryText.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(context, categoryBackgroundColor)
        ));
        holder.categoryText.setTextColor(ContextCompat.getColor(context, categoryTextColor));
        holder.amountText.setText(currencyFormat.format(expense.getAmount()));
        holder.deleteButton.setContentDescription(
                context.getString(
                        R.string.delete_expense_message,
                        expense.getTitle()
                )
        );

        holder.itemView.setOnClickListener(view -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                listener.onItemClick(expenses.get(currentPosition));
            }
        });
        holder.deleteButton.setOnClickListener(view -> {
            int currentPosition = holder.getAdapterPosition();
            if (currentPosition != RecyclerView.NO_POSITION) {
                listener.onDeleteClick(expenses.get(currentPosition));
            }
        });
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    private int getCategoryBackgroundColor(Category category) {
        switch (category) {
            case FOOD:
                return R.color.category_food_background;
            case TRAVEL:
                return R.color.category_travel_background;
            case STUDY:
                return R.color.category_study_background;
            case ENTERTAINMENT:
                return R.color.category_entertainment_background;
            case BILLS:
                return R.color.category_bills_background;
            default:
                return R.color.category_other_background;
        }
    }

    private int getCategoryTextColor(Category category) {
        switch (category) {
            case FOOD:
                return R.color.category_food_text;
            case TRAVEL:
                return R.color.category_travel_text;
            case STUDY:
                return R.color.category_study_text;
            case ENTERTAINMENT:
                return R.color.category_entertainment_text;
            case BILLS:
                return R.color.category_bills_text;
            default:
                return R.color.category_other_text;
        }
    }

    /**
     * Reports expense row actions to the Activity that owns the list.
     * Demonstrates an interface used for callbacks.
     */
    public interface OnItemClickListener {
        void onItemClick(Expense expense);

        void onDeleteClick(Expense expense);
    }

    /**
     * Holds references to the views in one expense row.
     * Demonstrates an inner class used by a RecyclerView adapter.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView dateText;
        private final TextView categoryText;
        private final TextView amountText;
        private final ImageButton deleteButton;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.expenseTitleText);
            dateText = itemView.findViewById(R.id.expenseDateText);
            categoryText = itemView.findViewById(R.id.expenseCategoryText);
            amountText = itemView.findViewById(R.id.expenseAmountText);
            deleteButton = itemView.findViewById(R.id.deleteExpenseButton);
        }
    }
}
