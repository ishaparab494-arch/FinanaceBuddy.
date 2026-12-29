package financebuddy.dao;

import financebuddy.model.Goal;

import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/*
 * ===========================================================
 *  
 * ===========================================================
 *  The ONLY class that writes SQL for the `goals` table:
 *  add a goal, list a user's goals, update the saved amount
 *  (the "Add saved amount" button), and delete a goal.
 * ===========================================================
 */
/**
 * GoalDAO
 * -------------------------------------------------------------
 * All SQL for the `goals` table.
 * -------------------------------------------------------------
 */
public class GoalDAO extends BaseDAO {

    /**
     * Adds a new goal for a user (e.g. "Laptop", target ₹60,000).
     */
    public boolean addGoal(Goal goal) {
        String sql = "INSERT INTO goals (user_id, goal_name, target_amount, saved_amount, target_date) " +
                     "VALUES (?, ?, ?, ?, ?)";

        Date targetDate = goal.getTargetDate() != null ? Date.valueOf(goal.getTargetDate()) : null;

        int rowsChanged = executeUpdate(sql,
                goal.getUserId(),
                goal.getGoalName(),
                goal.getTargetAmount(),
                goal.getSavedAmount(),
                targetDate);

        return rowsChanged > 0;
    }

    /**
     * Returns all goals belonging to a user.
     */
    public List<Goal> getGoalsByUser(int userId) {
        String sql = "SELECT * FROM goals WHERE user_id = ?";
        return executeQuery(sql, this::mapRowToGoal, userId);
    }

    /**
     * Updates how much a user has saved toward a specific goal.
     */
    public boolean updateSavedAmount(int goalId, double newSavedAmount) {
        String sql = "UPDATE goals SET saved_amount = ? WHERE goal_id = ?";
        int rowsChanged = executeUpdate(sql, newSavedAmount, goalId);
        return rowsChanged > 0;
    }

    /**
     * Removes a goal entirely - used when the user marks a goal as
     * achieved/completed, so it no longer clutters the active
     * Goals list on the Dashboard.
     */
    public boolean deleteGoal(int goalId) {
        String sql = "DELETE FROM goals WHERE goal_id = ?";
        int rowsChanged = executeUpdate(sql, goalId);
        return rowsChanged > 0;
    }

    private Goal mapRowToGoal(ResultSet rs) throws SQLException {
        Date sqlDate = rs.getDate("target_date");
        return new Goal(
                rs.getInt("goal_id"),
                rs.getInt("user_id"),
                rs.getString("goal_name"),
                rs.getDouble("target_amount"),
                rs.getDouble("saved_amount"),
                sqlDate != null ? sqlDate.toLocalDate() : null
        );
    }
}
