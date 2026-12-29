package financebuddy.ui;

import financebuddy.dao.ExpenseDAO;
import financebuddy.dao.GoalDAO;
import financebuddy.model.Goal;
import financebuddy.model.User;
import financebuddy.service.FinanceService;
import financebuddy.ui.components.GoalRingPanel;
import financebuddy.ui.components.IconHelper;
import financebuddy.ui.components.RoundedButton;
import financebuddy.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Opens when you click a goal. Shows the progress ring, the minimum
 *  weekly amount needed, and the buttons for that ONE goal:
 *    Add saved amount -> saved = saved + amount (must be > 0), then DB update
 *    Set goal as reached / Delete -> removes the goal
 *  Weekly amount = (target - saved) / weeks left until the target date.
 * ===========================================================
 */
/**
 * GoalDetailPanel
 * -------------------------------------------------------------
 * The screen opened by tapping a goal on the Dashboard. Shows the
 * progress ring, the minimum weekly amount needed, and the actions
 * for that ONE goal: Add saved amount, Set goal as reached, Delete.
 * Keeping the actions here (instead of cramming buttons into every
 * Dashboard row) is what keeps the Dashboard clean.
 * -------------------------------------------------------------
 */
public class GoalDetailPanel extends JPanel {

    private final MainFrame mainFrame;
    private final GoalDAO goalDAO = new GoalDAO();
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final FinanceService financeService = new FinanceService();

    private final JPanel contentPanel = new JPanel();
    private Goal goal;

    public GoalDetailPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    /** Loads a goal into the screen and rebuilds it. */
    public void showGoal(Goal goal) {
        this.goal = goal;
        rebuild();
    }

    private void rebuild() {
        contentPanel.removeAll();
        User user = mainFrame.getCurrentUser();
        if (user == null || goal == null) return;

        JPanel backRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        backRow.setOpaque(false);
        backRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        JButton back = new RoundedButton("\u2190 Back to Dashboard", UITheme.TEXT_SECONDARY);
        back.addActionListener(e -> mainFrame.showDashboard());
        backRow.add(back);
        backRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        contentPanel.add(backRow);
        contentPanel.add(Box.createVerticalStrut(18));

        // Header: icon + name + target date
        JPanel header = UITheme.emojiTitle(IconHelper.goalIcon(goal.getGoalName()),
                goal.getGoalName(), UITheme.FONT_HEADING, UITheme.TEXT_DARK);
        header.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(header);

        String dateText = goal.getTargetDate() == null
                ? "No target date"
                : "Target date " + goal.getTargetDate().format(DateTimeFormatter.ofPattern("dd/MM/yy"));
        contentPanel.add(centered(dateText, UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
        contentPanel.add(Box.createVerticalStrut(16));

        // Progress ring
        Color goalColor = IconHelper.goalColor(goal.getGoalName());
        String amounts = "\u20B9" + fmt(goal.getSavedAmount()) + " / \u20B9" + fmt(goal.getTargetAmount());
        GoalRingPanel ring = new GoalRingPanel(goal.getProgressPercent(), amounts, goalColor);
        ring.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(ring);
        contentPanel.add(Box.createVerticalStrut(18));

        boolean reached = goal.getSavedAmount() >= goal.getTargetAmount();

        if (reached) {
            contentPanel.add(centered("Goal fully funded!", new Font("Arial", Font.BOLD, 18), UITheme.SUCCESS_GREEN));
        } else {
            contentPanel.add(centered("Minimum weekly amount to reach goal", UITheme.FONT_BODY, UITheme.TEXT_SECONDARY));
            contentPanel.add(centered("\u20B9" + fmt(minimumWeeklyAmount()), new Font("Arial", Font.BOLD, 24), UITheme.TEXT_DARK));
            contentPanel.add(Box.createVerticalStrut(10));

            double totalExpenses = expenseDAO.getTotalExpenses(user.getUserId());
            double monthlySavings = financeService.calculateSavings(user.getIncome(), totalExpenses);
            String advice = financeService.buildGoalAdvice(goal, monthlySavings);
            JLabel adviceLabel = new JLabel("<html><body style='width:360px;text-align:center'>" + advice + "</body></html>");
            adviceLabel.setFont(UITheme.FONT_SMALL);
            adviceLabel.setForeground(UITheme.TEXT_SECONDARY);
            adviceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            contentPanel.add(adviceLabel);
        }

        contentPanel.add(Box.createVerticalStrut(24));

        // Actions
        JButton addSaved = new RoundedButton("Add saved amount", UITheme.PRIMARY_ACCENT);
        addSaved.setAlignmentX(Component.CENTER_ALIGNMENT);
        addSaved.addActionListener(e -> handleAddSaved());
        contentPanel.add(addSaved);
        contentPanel.add(Box.createVerticalStrut(10));

        JButton setReached = new RoundedButton("Set goal as reached", UITheme.SUCCESS_GREEN);
        setReached.setAlignmentX(Component.CENTER_ALIGNMENT);
        setReached.addActionListener(e -> handleSetReached());
        contentPanel.add(setReached);
        contentPanel.add(Box.createVerticalStrut(10));

        JButton delete = new RoundedButton("Delete goal", UITheme.TEXT_SECONDARY);
        delete.setAlignmentX(Component.CENTER_ALIGNMENT);
        delete.addActionListener(e -> handleDelete());
        contentPanel.add(delete);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * Remaining amount divided by the weeks left until the target
     * date. With no target date set, a 12-week window is assumed so
     * there's still a sensible number to show. A date already in
     * the past counts as 1 week (the whole remainder is due now).
     */
    private double minimumWeeklyAmount() {
        // Step 1: how much is still left to save
        double remaining = Math.max(0, goal.getTargetAmount() - goal.getSavedAmount());
        // Step 2: how many weeks are left (12 if the user gave no date)
        long weeks = 12;
        if (goal.getTargetDate() != null) {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), goal.getTargetDate());
            weeks = Math.max(1, (long) Math.ceil(days / 7.0));
        }
        // Step 3: spread the remaining amount evenly over those weeks
        return remaining / weeks;
    }

    private void handleAddSaved() {
        String input = JOptionPane.showInputDialog(this,
                "How much did you save toward \"" + goal.getGoalName() + "\"? (\u20B9)",
                "Add saved amount", JOptionPane.PLAIN_MESSAGE);
        if (input == null) return; // cancelled

        double amount;
        try {
            amount = Double.parseDouble(input.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }
        // Same rule as expenses: never zero or negative.
        if (amount <= 0) {
            JOptionPane.showMessageDialog(this, "Amount must be greater than 0.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double newSaved = goal.getSavedAmount() + amount;
        if (goalDAO.updateSavedAmount(goal.getGoalId(), newSaved)) {
            goal.setSavedAmount(newSaved);
            if (newSaved >= goal.getTargetAmount()) {
                JOptionPane.showMessageDialog(this, "You've fully funded this goal. Nice work!");
            }
            rebuild();
        }
    }

    private void handleSetReached() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Set \"" + goal.getGoalName() + "\" as reached?",
                "Set goal as reached", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            goalDAO.deleteGoal(goal.getGoalId());
            mainFrame.showDashboard();
        }
    }

    private void handleDelete() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete \"" + goal.getGoalName() + "\"? This cannot be undone.",
                "Delete goal", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            goalDAO.deleteGoal(goal.getGoalId());
            mainFrame.showDashboard();
        }
    }

    private JLabel centered(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    private String fmt(double amount) {
        return String.format("%,.0f", amount);
    }
}
