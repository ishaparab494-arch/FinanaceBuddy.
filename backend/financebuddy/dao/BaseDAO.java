package financebuddy.dao;

import financebuddy.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
 * ===========================================================
 * 
 * ===========================================================
 *  Every database action needs the same steps: open a connection,
 *  prepare the SQL, fill in the ? values, run it, close everything.
 *  Instead of repeating those steps in every method, BaseDAO does them
 *  ONCE and the other DAOs just reuse it (inheritance: UserDAO extends BaseDAO).
 *
 *    executeUpdate  -> INSERT / UPDATE / DELETE (changes data)
 *    executeInsert  -> INSERT and give back the new auto-generated id
 *    executeQuery   -> SELECT: reads rows and turns EACH row into a Java
 *                      object using a RowMapper
 *                   -> means "any type", so one method can return a list of
 *                      Users, Expenses or Goals (this is called a generic).
 *    Object... params -> means "any number of values" for the ? marks.
 * ===========================================================
 */
/**
 * BaseDAO
 * -------------------------------------------------------------
 * Holds the connection/PreparedStatement/try-catch boilerplate
 * that was previously repeated in every DAO method. UserDAO,
 * ExpenseDAO, and GoalDAO all extend this class and just call
 * these three methods instead of writing JDBC plumbing by hand.
 *
 * Three methods, three jobs:
 *   - executeUpdate()  -> for INSERT/UPDATE where we don't need
 *                         the generated ID back (e.g. UPDATE goals)
 *   - executeInsert()  -> for INSERT where we DO need the new
 *                         auto-generated ID back (e.g. new user)
 *   - executeQuery()   -> for SELECT statements, returns a list
 *                         built using the caller's RowMapper
 * -------------------------------------------------------------
 */
public abstract class BaseDAO {

    /**
     * Runs an INSERT/UPDATE/DELETE and returns how many rows changed.
     * Example: executeUpdate("UPDATE goals SET saved_amount = ? WHERE goal_id = ?", 500.0, 3)
     */
    protected int executeUpdate(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, params);
            return stmt.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Database update error: " + e.getMessage());
            return 0;
        }
    }

    /**
     * Runs an INSERT and returns the auto-generated key (e.g. the
     * new user_id). Returns -1 if the insert failed.
     */
    protected int executeInsert(String sql, Object... params) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindParams(stmt, params);
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println("Database insert error: " + e.getMessage());
        }
        return -1;
    }

    /**
     * Runs a SELECT and returns a list of objects, built by passing
     * each row through the given RowMapper.
     * Example: executeQuery("SELECT * FROM goals WHERE user_id = ?", this::mapRowToGoal, userId)
     */
    protected <T> List<T> executeQuery(String sql, RowMapper<T> mapper, Object... params) {
        List<T> results = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            bindParams(stmt, params);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapper.mapRow(rs));
                }
            }

        } catch (SQLException e) {
            System.out.println("Database query error: " + e.getMessage());
        }
        return results;
    }

    /**
     * Convenience wrapper for queries expected to return ONE row
     * (e.g. login, getUserById). Returns null if no row matched.
     */
    protected <T> T executeQuerySingle(String sql, RowMapper<T> mapper, Object... params) {
        List<T> results = executeQuery(sql, mapper, params);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Fills in the "?" placeholders of a PreparedStatement using
     * setObject(), which works for String, int, double, java.sql.Date,
     * etc. without us needing a switch statement for every type.
     */
    private void bindParams(PreparedStatement stmt, Object... params) throws SQLException {
        // Fill the ? marks in the SQL, in order. JDBC counts from 1, not 0.
        // Using ? (PreparedStatement) instead of joining strings together
        // also protects against SQL injection.
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
}
