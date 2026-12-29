package financebuddy.dao;

import financebuddy.model.Expense;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The ONLY class that writes SQL for the `expenses` table:
 *  add an expense, list a user's expenses, total them (SQL SUM), and
 *  group them by category (SQL GROUP BY) for the charts.
 * ===========================================================
 */
/**
 * ExpenseDAO
 * -------------------------------------------------------------
 * All SQL for the `expenses` table.
 * -------------------------------------------------------------
 */
public class ExpenseDAO extends BaseDAO {

    /**
     * Adds a new expense row for a user.
     */
    public boolean addExpense(Expense expense) {
        String sql = "INSERT INTO expenses (user_id, category, amount, expense_date) " +
                     "VALUES (?, ?, ?, ?)";

        int rowsChanged = executeUpdate(sql,
                expense.getUserId(),
                expense.getCategory(),
                expense.getAmount(),
                Date.valueOf(expense.getExpenseDate()));

        return rowsChanged > 0;
    }

    /**
     * Changes the category and amount of ONE existing expense
     * (the "Edit" feature).
     * In simple words: UPDATE expenses SET category=?, amount=?
     * WHERE this expense id belongs to this user.
     * "AND user_id = ?" makes sure a user can only change their OWN
     * expenses. Returns true if one row was changed.
     */
    public boolean updateExpense(int expenseId, int userId, String category, double amount) {
        String sql = "UPDATE expenses SET category = ?, amount = ? "
                + "WHERE expense_id = ? AND user_id = ?";
        return executeUpdate(sql, category, amount, expenseId, userId) > 0;
    }

    /**
     * Removes ONE expense (the "Delete" feature).
     * Again "AND user_id = ?" so users can only delete their own.
     */
    public boolean deleteExpense(int expenseId, int userId) {
        String sql = "DELETE FROM expenses WHERE expense_id = ? AND user_id = ?";
        return executeUpdate(sql, expenseId, userId) > 0;
    }

    /**
     * Returns every expense a user has logged, most recent first.
     */
    public List<Expense> getExpensesByUser(int userId) {
        String sql = "SELECT * FROM expenses WHERE user_id = ? ORDER BY expense_date DESC";
        return executeQuery(sql, this::mapRowToExpense, userId);
    }

    /**
     * Adds up all of a user's expenses directly in SQL (SUM) -
     * faster than pulling every row into Java and adding them here.
     */
    public double getTotalExpenses(int userId) {
        String sql = "SELECT SUM(amount) AS total FROM expenses WHERE user_id = ?";

        Double total = executeQuerySingle(sql, rs -> rs.getDouble("total"), userId);
        return total != null ? total : 0;
    }

    /**
     * Groups a user's expenses by category and sums each group -
     * used for the "Spending by Category" chart in Money Summary.
     * GROUP BY runs in SQL rather than in Java for the same reason
     * getTotalExpenses() uses SUM() - it's what the database is
     * built to do efficiently.
     */
    public List<CategoryTotal> getCategoryTotals(int userId) {
        String sql = "SELECT category, SUM(amount) AS total FROM expenses "
                + "WHERE user_id = ? GROUP BY category ORDER BY total DESC";
        return executeQuery(sql, rs -> new CategoryTotal(
                rs.getString("category"), rs.getDouble("total")), userId);
    }

    /** Small holder: one category's total spend, for the breakdown chart. */
    public static class CategoryTotal {
        public final String category;
        public final double total;

        public CategoryTotal(String category, double total) {
            this.category = category;
            this.total = total;
        }
    }

    private Expense mapRowToExpense(ResultSet rs) throws SQLException {
        return new Expense(
                rs.getInt("expense_id"),
                rs.getInt("user_id"),
                rs.getString("category"),
                rs.getDouble("amount"),
                rs.getDate("expense_date").toLocalDate()
        );
    }
}
