package financebuddy.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A tiny interface with ONE job: turn ONE database row into ONE Java
 *  object. BaseDAO doesn't know if a row is a User or an Expense, so each
 *  DAO passes in its own "how to convert" instructions, e.g.
 *      rs -> new Expense(rs.getInt("expense_id"), ...)
 *  The "rs -> ..." part is a lambda: a short way to write a small method.
 * ===========================================================
 */
/**
 * RowMapper
 * -------------------------------------------------------------
 * A tiny functional interface: "given one row of a ResultSet,
 * turn it into a Java object."
 *
 * Why we need this: BaseDAO's executeQuery() method runs the SQL
 * and loops through the rows, but it doesn't know HOW to turn a
 * row into a User vs an Expense vs a Goal. Each DAO passes in its
 * own mapping logic as a lambda, e.g.:
 *
 *   executeQuery(sql, rs -> new User(rs.getInt("user_id"), ...), userId);
 *
 * This is the same pattern used by real frameworks like Spring's
 * JdbcTemplate (it has a RowMapper interface too).
 * -------------------------------------------------------------
 */
@FunctionalInterface
public interface RowMapper<T> {
    T mapRow(ResultSet rs) throws SQLException;
}
