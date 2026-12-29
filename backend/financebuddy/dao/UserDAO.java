package financebuddy.dao;

import financebuddy.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  DAO = Data Access Object. This is the ONLY class that writes SQL for
 *  the `users` table. Other classes just call registerUser(), login() or
 *  getUserById() and never see any SQL.
 * ===========================================================
 */
/**
 * UserDAO ("Data Access Object")
 * -------------------------------------------------------------
 * All SQL for the `users` table. Notice each method here is now
 * just: build the SQL string, list the params, hand both to
 * BaseDAO. No connection-opening or try-catch boilerplate - that
 * all lives in BaseDAO now.
 * -------------------------------------------------------------
 */
public class UserDAO extends BaseDAO {

    /**
     * Inserts a new user (Register screen).
     * Returns the generated userId, or -1 if it failed.
     */
    public int registerUser(User user) {
        String sql = "INSERT INTO users (name, age, earning_status, income, username, password) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        return executeInsert(sql,
                user.getName(),
                user.getAge(),
                user.getEarningStatus(),
                user.getIncome(),
                user.getUsername(),
                user.getPassword());
    }

    /**
     * Looks up a user by username + password (Login screen).
     * Returns the User if credentials match, or null if not.
     */
    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        return executeQuerySingle(sql, this::mapRowToUser, username, password);
    }

    /**
     * Fetches a single user by their ID (e.g. refreshing the
     * Dashboard after login).
     */
    public User getUserById(int userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        return executeQuerySingle(sql, this::mapRowToUser, userId);
    }

    /**
     * Converts one ResultSet row into a User object.
     * Passed around as a method reference (this::mapRowToUser)
     * so BaseDAO can call it on every row it finds.
     */
    private User mapRowToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("user_id"),
                rs.getString("name"),
                rs.getInt("age"),
                rs.getString("earning_status"),
                rs.getDouble("income"),
                rs.getString("username"),
                rs.getString("password")
        );
    }
}
