package financebuddy.model;

import java.time.LocalDate;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  A Goal object holds ONE savings goal: name, target amount, amount
 *  saved so far, and an optional target date. It matches one row of the
 *  `goals` table. The only logic here is getProgressPercent(), which
 *  gives saved/target as a percentage (never more than 100).
 * ===========================================================
 */
/**
 * Goal
 * -------------------------------------------------------------
 * Mirrors one row of the `goals` table.
 * Example: goalName="Laptop", targetAmount=60000, savedAmount=20000
 * -------------------------------------------------------------
 */
public class Goal {

    private int goalId;
    private int userId;
    private String goalName;
    private double targetAmount;
    private double savedAmount;
    private LocalDate targetDate;

    // Used when adding a NEW goal (no goalId yet).
    public Goal(int userId, String goalName, double targetAmount,
                double savedAmount, LocalDate targetDate) {
        this.userId = userId;
        this.goalName = goalName;
        this.targetAmount = targetAmount;
        this.savedAmount = savedAmount;
        this.targetDate = targetDate;
    }

    // Used when LOADING a goal that already exists.
    public Goal(int goalId, int userId, String goalName, double targetAmount,
                double savedAmount, LocalDate targetDate) {
        this(userId, goalName, targetAmount, savedAmount, targetDate);
        this.goalId = goalId;
    }

    public int getGoalId() { return goalId; }
    public void setGoalId(int goalId) { this.goalId = goalId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getGoalName() { return goalName; }
    public void setGoalName(String goalName) { this.goalName = goalName; }

    public double getTargetAmount() { return targetAmount; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }

    public double getSavedAmount() { return savedAmount; }
    public void setSavedAmount(double savedAmount) { this.savedAmount = savedAmount; }

    public LocalDate getTargetDate() { return targetDate; }
    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    /**
     * Simple helper: how close the user is to this goal, as a
     * percentage (0-100). The UI (progress bars) will use this.
     */
    public double getProgressPercent() {
        if (targetAmount <= 0) return 0;
        double percent = (savedAmount / targetAmount) * 100;
        return Math.min(percent, 100); // never show more than 100%
    }

    @Override
    public String toString() {
        return goalName + ": ₹" + savedAmount + " / ₹" + targetAmount;
    }
}
