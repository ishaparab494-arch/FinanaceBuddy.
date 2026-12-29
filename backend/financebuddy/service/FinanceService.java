package financebuddy.service;

import financebuddy.dao.ExpenseDAO;
import financebuddy.dao.UserDAO;
import financebuddy.model.Goal;
import financebuddy.model.User;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The "money maths" class. It does NOT draw anything and does NOT write
 *  SQL - it asks the DAOs for numbers, then calculates:
 *    savings         = income - total expenses
 *    savings percent = savings / income * 100
 *    also builds the friendly message and the one-line goal advice.
 *  Keeping calculations here (not inside the screens) is the idea of
 *  a "service layer": screens show things, services decide things.
 * ===========================================================
 */
/**
 * FinanceService
 * -------------------------------------------------------------
 * This is the "brain" behind the Dashboard and Money Summary.
 * It does NOT touch Swing, and it does NOT write SQL directly -
 * it asks the DAOs for data, then does the math.
 *
 * Why separate this from the DAO and the UI?
 * - The DAO's job is just "get/save data."
 * - The UI's job is just "show things and react to clicks."
 * - Calculations like "Savings = Income - Expenses" belong in
 *   their own layer so they can be tested on their own (e.g. in
 *   a simple main() method) without opening any window at all.
 * -------------------------------------------------------------
 */
public class FinanceService {

    private final UserDAO userDAO;
    private final ExpenseDAO expenseDAO;

    public FinanceService() {
        this.userDAO = new UserDAO();
        this.expenseDAO = new ExpenseDAO();
    }

    /**
     * Core formula: Savings = Income - Total Expenses.
     * Kept as its own method (rather than buried inside a bigger
     * method) so it's easy to find, read, and unit-test.
     */
    public double calculateSavings(double income, double totalExpenses) {
        return income - totalExpenses;
    }

    /**
     * Savings as a percentage of income.
     * Example: income=10000, expenses=7000 -> savings=3000 -> 30%
     *
     * Guards against dividing by zero if income is 0 (e.g. a user
     * who hasn't set up their allowance/income yet).
     */
    public double calculateSavingsPercent(double income, double savings) {
        if (income <= 0) {
            return 0;
        }
        return (savings / income) * 100;
    }

    /**
     * Builds the full Money Summary for a user: pulls their income
     * from UserDAO, their total expenses from ExpenseDAO, then runs
     * the calculations above. This is the single method the
     * Dashboard UI will call to fill the Money Summary card.
     */
    public MoneySummary getMoneySummary(int userId) {
        User user = userDAO.getUserById(userId);
        if (user == null) {
            // Defensive check: if somehow called with an invalid
            // userId, return an empty summary instead of crashing.
            return new MoneySummary(0, 0, 0, 0, "No user data found.");
        }

        double income = user.getIncome();
        double totalExpenses = expenseDAO.getTotalExpenses(userId);
        double savings = calculateSavings(income, totalExpenses);
        double savingsPercent = calculateSavingsPercent(income, savings);

        return new MoneySummary(income, totalExpenses, savings, savingsPercent,
                buildInsightMessage(savingsPercent));
    }

    /**
     * Turns a savings percentage into a short, friendly message -
     * this is the "🎉 You saved 30% this month!" line from the
     * Money Summary card. Simple if-else, no AI needed, matching
     * the project's "keep it simple" design philosophy.
     */
    private String buildInsightMessage(double savingsPercent) {
        if (savingsPercent >= 30) {
            return "Great job! You saved " + Math.round(savingsPercent) + "% this month!";
        } else if (savingsPercent >= 10) {
            return "You saved " + Math.round(savingsPercent) + "% this month. Keep it up!";
        } else if (savingsPercent > 0) {
            return "You saved a little this month (" + Math.round(savingsPercent) + "%). Every bit counts!";
        } else {
            return "You didn't save anything this month — let's work on that together.";
        }
    }

    /**
     * Builds a one-line, plain-English piece of advice for a
     * goal, based on the user's current monthly savings rate -
     * this replaces a bare "0% complete" label with something
     * actually useful: how long it will realistically take, and
     * how much to set aside each month to get there.
     */
    public String buildGoalAdvice(Goal goal, double monthlySavings) {
        double remaining = goal.getTargetAmount() - goal.getSavedAmount();

        if (remaining <= 0) {
            return "Goal reached! Nicely done.";
        }
        if (monthlySavings <= 0) {
            return "\u20B9" + Math.round(remaining) + " to go - but your expenses currently match or "
                    + "exceed your income, so reduce spending to start making progress here.";
        }

        int monthsNeeded = (int) Math.ceil(remaining / monthlySavings);
        // Always state the actual remaining amount up front - a
        // bare "X months" estimate with no number attached was the
        // confusing part before.
        if (monthsNeeded <= 1) {
            return "\u20B9" + Math.round(remaining) + " to go - you're on track to reach this "
                    + "within a month at your current pace.";
        }
        return "\u20B9" + Math.round(remaining) + " to go - about " + monthsNeeded
                + " months at your current pace (\u20B9" + Math.round(monthlySavings) + "/month saved).";
    }

    /**
     * Small "data holder" class just for carrying the 4 Money
     * Summary numbers + insight message together as one object,
     * instead of returning 5 separate values from getMoneySummary().
     */
    public static class MoneySummary {
        public final double income;
        public final double totalExpenses;
        public final double savings;
        public final double savingsPercent;
        public final String insightMessage;

        public MoneySummary(double income, double totalExpenses, double savings,
                             double savingsPercent, String insightMessage) {
            this.income = income;
            this.totalExpenses = totalExpenses;
            this.savings = savings;
            this.savingsPercent = savingsPercent;
            this.insightMessage = insightMessage;
        }
    }
}
