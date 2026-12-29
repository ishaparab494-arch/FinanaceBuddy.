package financebuddy.model;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A User object is like a small box holding one person's details
 *  (name, age, income, username, password). It has NO logic - it only
 *  stores data. We create one when someone registers, and the database
 *  gives us one back when someone logs in.
 *  Each field here matches one column of the `users` table.
 * ===========================================================
 */
/**
 * User
 * -------------------------------------------------------------
 * A plain "data holder" class - it has no logic in it, just the
 * fields that match one row of the `users` table.
 *
 * Classes like this are often called POJOs (Plain Old Java
 * Objects) or "models". The DAO fills them with data from the
 * database, and the UI reads from them to display things.
 * -------------------------------------------------------------
 */
public class User {

    private int userId;
    private String name;
    private int age;
    private String earningStatus; // "ALLOWANCE", "EARNING", or "STARTING"
    private double income;
    private String username;
    private String password;

    // Constructor used when creating a NEW user (no userId yet -
    // MySQL will generate it automatically on insert).
    public User(String name, int age, String earningStatus,
                double income, String username, String password) {
        this.name = name;
        this.age = age;
        this.earningStatus = earningStatus;
        this.income = income;
        this.username = username;
        this.password = password;
    }

    // Constructor used when LOADING a user that already exists
    // in the database (we already know the userId).
    public User(int userId, String name, int age, String earningStatus,
                double income, String username, String password) {
        this(name, age, earningStatus, income, username, password);
        this.userId = userId;
    }

    // --- Getters and setters ---
    // These let other classes read/update the fields safely
    // instead of accessing them directly.

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getEarningStatus() { return earningStatus; }
    public void setEarningStatus(String earningStatus) { this.earningStatus = earningStatus; }

    public double getIncome() { return income; }
    public void setIncome(double income) { this.income = income; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return "User{" + "userId=" + userId + ", name='" + name + '\'' +
                ", earningStatus='" + earningStatus + '\'' + ", income=" + income + '}';
    }
}
