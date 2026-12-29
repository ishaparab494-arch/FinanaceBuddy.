package financebuddy.model;

import java.time.LocalDate;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  An Expense object holds ONE expense: category (Food, Travel...),
 *  amount, and date. It matches one row of the `expenses` table.
 *  It only stores data - no logic.
 * ===========================================================
 */
/**
 * Expense
 * -------------------------------------------------------------
 * Mirrors one row of the `expenses` table.
 * Example: category="Food", amount=1500.00, expenseDate=2026-09-10
 * -------------------------------------------------------------
 */
public class Expense {

    private int expenseId;
    private int userId;
    private String category;
    private double amount;
    private LocalDate expenseDate;

    // Used when adding a NEW expense (no expenseId yet).
    public Expense(int userId, String category, double amount, LocalDate expenseDate) {
        this.userId = userId;
        this.category = category;
        this.amount = amount;
        this.expenseDate = expenseDate;
    }

    // Used when LOADING an expense that already exists.
    public Expense(int expenseId, int userId, String category, double amount, LocalDate expenseDate) {
        this(userId, category, amount, expenseDate);
        this.expenseId = expenseId;
    }

    public int getExpenseId() { return expenseId; }
    public void setExpenseId(int expenseId) { this.expenseId = expenseId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

    @Override
    public String toString() {
        return category + ": ₹" + amount + " (" + expenseDate + ")";
    }
}
