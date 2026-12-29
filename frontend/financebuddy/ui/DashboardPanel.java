package financebuddy.ui;

import financebuddy.dao.ExpenseDAO;
import financebuddy.dao.GoalDAO;
import financebuddy.model.Expense;
import financebuddy.model.Goal;
import financebuddy.model.User;
import financebuddy.service.FinanceService;
import financebuddy.dao.ExpenseDAO.CategoryTotal;
import financebuddy.ui.components.BarChartPanel;
import financebuddy.ui.components.IconHelper;
import financebuddy.ui.components.RoundedButton;
import financebuddy.ui.components.RoundedPanel;
import financebuddy.ui.components.PieChartPanel;
import financebuddy.ui.components.RoundedProgressBar;
import financebuddy.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The main screen. refreshDashboard() clears the screen and rebuilds
 *  every card (Coach banner, Expenses, Savings, Goals, Money Summary) from
 *  fresh database data - so after adding an expense or goal we just call it
 *  again and everything updates.
 *  "e -> ..." after addActionListener is a lambda: "when this button is
 *  clicked, run this code".
 * ===========================================================
 */
/**
 * DashboardPanel
 * -------------------------------------------------------------
 * The main tracking screen. The Coach banner sits prominently at
 * the TOP (not as a small nav tab) because Coach is meant to feel
 * like Finance Buddy's standout feature. Below it: Expenses,
 * Savings, Goals, and Money Summary cards.
 *
 * This panel is rebuilt (refreshDashboard()) every time it
 * becomes visible or data changes, so it's always showing the
 * latest numbers from the database.
 * -------------------------------------------------------------
 */
public class DashboardPanel extends JPanel {

    private final MainFrame mainFrame;
    private final ExpenseDAO expenseDAO = new ExpenseDAO();
    private final GoalDAO goalDAO = new GoalDAO();
    private final FinanceService financeService = new FinanceService();

    private JPanel contentPanel; // everything below gets rebuilt into here

    public DashboardPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(UITheme.BACKGROUND);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        scrollPane.setViewportView(contentPanel);
        add(scrollPane, BorderLayout.CENTER);
    }

    /**
     * Rebuilds the whole dashboard from the current user's data.
     * Called whenever the Dashboard becomes visible (after login,
     * after adding an expense/goal, after returning from Coach).
     */
    public void refreshDashboard() {
        contentPanel.removeAll();

        User user = mainFrame.getCurrentUser();
        if (user == null) return;

        contentPanel.add(buildCoachBanner());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(buildTopRow(user));
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(buildGoalsCard(user));
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(buildMoneySummaryCard(user));

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    /**
     * The highlighted "Finance Coach" banner at the very top.
     * drawBorder=false on the RoundedPanel - a light grey outline
     * would look wrong on top of a solid red fill.
     */
    private JPanel buildCoachBanner() {
        RoundedPanel banner = new RoundedPanel(UITheme.PRIMARY_ACCENT, UITheme.CARD_RADIUS, false);
        banner.setLayout(new BorderLayout());
        banner.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        banner.setAlignmentX(Component.LEFT_ALIGNMENT);
        banner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        // Built via UITheme.emojiTitle() so the star renders as an
        // actual icon instead of an empty box (the emoji needs its
        // own font - see UITheme.FONT_EMOJI for why).
        JPanel titleRow = UITheme.emojiTitle("\u2B50", "FINANCE COACH", UITheme.FONT_HEADING, Color.WHITE);

        JLabel subtitle = new JLabel("Your personalized guide to better money habits");
        subtitle.setFont(UITheme.FONT_BODY);
        subtitle.setForeground(new Color(255, 255, 255, 220));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleRow);
        textPanel.add(Box.createVerticalStrut(4));
        textPanel.add(subtitle);

        // Renamed from "EXPLORE" to "COACH" - it's the name of the
        // feature itself, not a generic "explore" action.
        JButton coachButton = new RoundedButton("COACH \u2192", Color.WHITE);
        coachButton.setForeground(UITheme.PRIMARY_ACCENT);
        coachButton.addActionListener(e -> mainFrame.showCoach());

        JPanel buttonWrapper = new JPanel(new GridBagLayout());
        buttonWrapper.setOpaque(false);
        buttonWrapper.add(coachButton);

        banner.add(textPanel, BorderLayout.WEST);
        banner.add(buttonWrapper, BorderLayout.EAST);
        return banner;
    }

    /** Expenses + Savings cards side by side. */
    private JPanel buildTopRow(User user) {
        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        double totalExpenses = expenseDAO.getTotalExpenses(user.getUserId());
        double savings = financeService.calculateSavings(user.getIncome(), totalExpenses);

        row.add(buildExpensesCard(user, totalExpenses));
        row.add(buildSavingsCard(user, savings));
        return row;
    }

    /**
     * Expenses card: now shows the actual list of logged expenses
     * (not just the total) - up to the 4 most recent, each with a
     * matching icon - plus the running total and Add button.
     */
    private RoundedPanel buildExpensesCard(User user, double totalExpenses) {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel label = cardLabel("EXPENSES");
        JLabel amount = amountLabel("\u20B9" + formatAmount(totalExpenses), UITheme.TEXT_DARK);

        card.add(label);
        card.add(Box.createVerticalStrut(6));
        card.add(amount);
        card.add(Box.createVerticalStrut(12));

        List<Expense> expenses = expenseDAO.getExpensesByUser(user.getUserId());
        if (expenses.isEmpty()) {
            JLabel empty = new JLabel("No expenses logged yet.");
            empty.setFont(UITheme.FONT_SMALL);
            empty.setForeground(UITheme.TEXT_SECONDARY);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(empty);
        } else {
            int shown = 0;
            for (Expense expense : expenses) {
                if (shown >= 4) break; // keep the card compact - just the recent few
                JPanel expenseRow = buildExpenseRow(expense);
                // Clicking a row opens the Edit / Delete dialog for that expense.
                attachClick(expenseRow, () -> {
                    if (openEditExpenseDialog(user, expense)) {
                        refreshDashboard();
                    }
                });
                card.add(expenseRow);
                card.add(Box.createVerticalStrut(6));
                shown++;
            }

            JLabel hint = new JLabel("Click an expense to edit or delete it");
            hint.setFont(UITheme.FONT_SMALL);
            hint.setForeground(UITheme.TEXT_SECONDARY);
            hint.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(hint);
        }

        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(14)); // breathing room above the buttons

        // Buttons side by side: Add Expense, and View all (only when there is something to view)
        JPanel buttonRow = new JPanel();
        buttonRow.setLayout(new BoxLayout(buttonRow, BoxLayout.X_AXIS));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton addButton = new RoundedButton("+ Add Expense", UITheme.PRIMARY_ACCENT);
        addButton.addActionListener(e -> openAddExpenseDialog(user));
        buttonRow.add(addButton);

        if (!expenses.isEmpty()) {
            JButton viewAllButton = new RoundedButton("View all", UITheme.TEXT_SECONDARY);
            viewAllButton.addActionListener(e -> openAllExpensesDialog(user));
            buttonRow.add(Box.createHorizontalStrut(10));
            buttonRow.add(viewAllButton);
        }
        card.add(buttonRow);

        return card;
    }

    // ------------------------------------------------------------
    // Edit / Delete expenses
    // ------------------------------------------------------------

    /**
     * Edit dialog for ONE expense. The fields start filled with the
     * current values. Three buttons: Save, Delete, Cancel.
     * Returns true if something changed, so the caller knows to
     * redraw the screen.
     * Validation is the same as when adding: category required,
     * amount must be a number greater than 0.
     */
    private boolean openEditExpenseDialog(User user, Expense expense) {
        JTextField categoryField = new JTextField(expense.getCategory());
        JTextField amountField = new JTextField(plainNumber(expense.getAmount()));

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Amount:"));
        form.add(amountField);

        Object[] options = {"Save", "Delete", "Cancel"};

        while (true) {
            // choice = position of the clicked button: 0 Save, 1 Delete, 2 Cancel
            int choice = JOptionPane.showOptionDialog(this, form, "Edit Expense",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);

            if (choice == 1) { // Delete - ask once more before removing
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Delete this expense? This cannot be undone.",
                        "Delete Expense", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    expenseDAO.deleteExpense(expense.getExpenseId(), user.getUserId());
                    return true;
                }
                continue; // said No: show the edit dialog again
            }

            if (choice != 0) {
                return false; // Cancel, or the window was closed
            }

            // Save: check the inputs first
            String category = categoryField.getText().trim();
            double amount;
            try {
                amount = Double.parseDouble(amountField.getText().trim());
            } catch (NumberFormatException ex) {
                showInvalid("Amount must be a number.");
                continue;
            }
            if (category.isEmpty() || amount <= 0) {
                showInvalid("Category is required and amount must be greater than 0.");
                continue;
            }

            expenseDAO.updateExpense(expense.getExpenseId(), user.getUserId(), category, amount);
            return true;
        }
    }

    /**
     * "View all" window: lists EVERY expense (the dashboard card only
     * shows the latest 4), each with an Edit button that opens the
     * same Edit / Delete dialog. When the window closes, the
     * dashboard is refreshed so the totals and charts are up to date.
     */
    private void openAllExpensesDialog(User user) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this),
                "All Expenses", Dialog.ModalityType.APPLICATION_MODAL);

        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        fillExpenseList(list, user);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        dialog.add(scroll, BorderLayout.CENTER);

        JButton closeButton = new RoundedButton("Close", UITheme.TEXT_SECONDARY);
        closeButton.addActionListener(e -> dialog.dispose());
        JPanel bottom = new JPanel();
        bottom.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        bottom.add(closeButton);
        dialog.add(bottom, BorderLayout.SOUTH);

        dialog.setSize(480, 480);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);   // waits here until the window is closed

        refreshDashboard();
    }

    /** (Re)builds the rows inside the "All Expenses" window from the database. */
    private void fillExpenseList(JPanel list, User user) {
        list.removeAll();

        List<Expense> all = expenseDAO.getExpensesByUser(user.getUserId());
        if (all.isEmpty()) {
            list.add(new JLabel("No expenses yet."));
        }

        for (Expense expense : all) {
            JPanel row = new JPanel();
            row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
            row.setOpaque(false);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            row.add(UITheme.emojiTitle(IconHelper.expenseIcon(expense.getCategory()),
                    expense.getCategory(), UITheme.FONT_BODY, UITheme.TEXT_DARK));
            row.add(Box.createHorizontalGlue());

            JLabel dateLabel = new JLabel(expense.getExpenseDate()
                    .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy")));
            dateLabel.setFont(UITheme.FONT_SMALL);
            dateLabel.setForeground(UITheme.TEXT_SECONDARY);
            row.add(dateLabel);
            row.add(Box.createHorizontalStrut(12));

            JLabel amountLabel = new JLabel("\u20B9" + formatAmount(expense.getAmount()));
            amountLabel.setFont(UITheme.FONT_SUBHEADING);
            amountLabel.setForeground(UITheme.TEXT_DARK);
            row.add(amountLabel);
            row.add(Box.createHorizontalStrut(12));

            JButton editButton = new RoundedButton("Edit", UITheme.PRIMARY_ACCENT);
            editButton.setFont(new Font("Arial", Font.BOLD, 12));
            editButton.setBorder(BorderFactory.createEmptyBorder(5, 14, 5, 14));
            editButton.addActionListener(e -> {
                if (openEditExpenseDialog(user, expense)) {
                    fillExpenseList(list, user); // redraw this list with the new data
                }
            });
            row.add(editButton);

            list.add(row);
            list.add(Box.createVerticalStrut(8));
        }

        list.revalidate();
        list.repaint();
    }

    /** 1500.0 -> "1500" (no ugly ".0" in the edit box). */
    private String plainNumber(double value) {
        if (value == Math.floor(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private JPanel buildExpenseRow(Expense expense) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JPanel iconText = UITheme.emojiTitle(
                IconHelper.expenseIcon(expense.getCategory()),
                expense.getCategory(),
                UITheme.FONT_SMALL,
                UITheme.TEXT_DARK);

        JLabel priceLabel = new JLabel("\u20B9" + formatAmount(expense.getAmount()));
        priceLabel.setFont(UITheme.FONT_SMALL);
        priceLabel.setForeground(UITheme.TEXT_SECONDARY);

        row.add(iconText);
        row.add(Box.createHorizontalGlue());
        row.add(priceLabel);
        return row;
    }

    private RoundedPanel buildSavingsCard(User user, double savings) {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        double percent = financeService.calculateSavingsPercent(user.getIncome(), savings);

        JLabel label = cardLabel("SAVINGS");
        JLabel amount = amountLabel("\u20B9" + formatAmount(savings), UITheme.SUCCESS_GREEN);
        JLabel percentLabel = new JLabel("Savings rate: " + Math.round(percent) + "%");
        percentLabel.setFont(UITheme.FONT_SMALL);
        percentLabel.setForeground(UITheme.TEXT_SECONDARY);
        percentLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedProgressBar progressBar = new RoundedProgressBar(UITheme.SUCCESS_GREEN);
        progressBar.setValue((int) percent);

        card.add(label);
        card.add(Box.createVerticalStrut(6));
        card.add(amount);
        card.add(Box.createVerticalGlue());
        card.add(percentLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(progressBar);
        return card;
    }

    /** Goals card: a progress row per goal, plus "+ Add Goal". */
    private RoundedPanel buildGoalsCard(User user) {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Short.MAX_VALUE));

        card.add(cardLabel("GOALS"));
        card.add(Box.createVerticalStrut(12));

        List<Goal> goals = goalDAO.getGoalsByUser(user.getUserId());
        if (goals.isEmpty()) {
            JLabel empty = new JLabel("No goals yet — add one to get started!");
            empty.setFont(UITheme.FONT_BODY);
            empty.setForeground(UITheme.TEXT_SECONDARY);
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(empty);
            // Space between the message and the button. Without it,
            // the button sat right under the text and looked too high.
            card.add(Box.createVerticalStrut(24));
        } else {
            // Current monthly savings capacity, used to turn each
            // goal's bare percentage into a real "how long will
            // this realistically take" piece of advice.
            double totalExpenses = expenseDAO.getTotalExpenses(user.getUserId());
            double monthlySavings = financeService.calculateSavings(user.getIncome(), totalExpenses);

            for (Goal goal : goals) {
                card.add(buildGoalRow(user, goal, monthlySavings));
                card.add(Box.createVerticalStrut(18)); // breathing room between goals
            }
            card.add(Box.createVerticalStrut(6)); // extra gap before the button so it isn't cramped against the last goal
        }

        JButton addGoalButton = new RoundedButton("+ Add Goal", UITheme.SUCCESS_GREEN);
        addGoalButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        addGoalButton.addActionListener(e -> openAddGoalDialog(user));
        card.add(addGoalButton);

        return card;
    }

    /**
     * One goal's row on the Dashboard - deliberately compact and
     * action-free, like the goal list in the reference app: icon +
     * name, a colored progress bar, and Saved / Goal amounts. The
     * whole row is clickable and opens the Goal Detail screen,
     * where the real actions live (Add saved amount, Set as
     * reached, Delete) - so the Dashboard isn't cluttered with
     * buttons on every row.
     */
    private JPanel buildGoalRow(User user, Goal goal, double monthlySavings) {
        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));

        boolean achieved = goal.getSavedAmount() >= goal.getTargetAmount();
        Color goalColor = IconHelper.goalColor(goal.getGoalName());

        JPanel nameRow = UITheme.emojiTitle(
                IconHelper.goalIcon(goal.getGoalName()),
                goal.getGoalName(),
                UITheme.FONT_SUBHEADING,
                UITheme.TEXT_DARK);
        JLabel viewLabel = new JLabel("View \u203A");
        viewLabel.setFont(UITheme.FONT_SMALL);
        viewLabel.setForeground(UITheme.PRIMARY_ACCENT);
        nameRow.add(Box.createHorizontalGlue());
        nameRow.add(viewLabel);

        String dateText = goal.getTargetDate() == null
                ? "No target date"
                : "Target date " + goal.getTargetDate().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yy"));
        JLabel dateLabel = new JLabel(dateText);
        dateLabel.setFont(UITheme.FONT_SMALL);
        dateLabel.setForeground(UITheme.TEXT_SECONDARY);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        RoundedProgressBar bar = new RoundedProgressBar(achieved ? UITheme.SUCCESS_GREEN : goalColor);
        bar.setValue((int) goal.getProgressPercent());

        JPanel amountsRow = new JPanel();
        amountsRow.setLayout(new BoxLayout(amountsRow, BoxLayout.X_AXIS));
        amountsRow.setOpaque(false);
        amountsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel savedLabel = new JLabel("Saved: \u20B9" + formatAmount(goal.getSavedAmount()));
        savedLabel.setFont(new Font("Arial", Font.BOLD, 12));
        savedLabel.setForeground(UITheme.SUCCESS_GREEN);
        JLabel goalLabel = new JLabel("Goal: \u20B9" + formatAmount(goal.getTargetAmount()));
        goalLabel.setFont(new Font("Arial", Font.BOLD, 12));
        goalLabel.setForeground(UITheme.TEXT_DARK);
        amountsRow.add(savedLabel);
        amountsRow.add(Box.createHorizontalGlue());
        amountsRow.add(goalLabel);

        row.add(nameRow);
        row.add(Box.createVerticalStrut(2));
        row.add(dateLabel);
        row.add(Box.createVerticalStrut(8));
        row.add(bar);
        row.add(Box.createVerticalStrut(6));
        row.add(amountsRow);

        if (achieved) {
            row.add(Box.createVerticalStrut(6));
            JPanel done = UITheme.emojiTitle("\uD83C\uDF89", "Goal reached - open it to finish",
                    UITheme.FONT_SMALL, UITheme.SUCCESS_GREEN);
            row.add(done);
        }

        attachClick(row, () -> mainFrame.showGoalDetail(goal));
        return row;
    }

    /**
     * Makes a goal row clickable. A row contains smaller things
     * (labels, the bar...). In Swing, a click on a label does NOT count
     * as a click on the row, so we add the click listener to the row
     * AND to everything inside it.
     * "Runnable action" = the code to run when clicked (here: open
     * the Goal Detail screen).
     */
    private void attachClick(Component c, Runnable action) {
        c.setCursor(new Cursor(Cursor.HAND_CURSOR)); // hand cursor so it looks clickable
        c.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                action.run();
            }
        });
        // Recursion: this method calls ITSELF for every child, so
        // children of children also become clickable.
        if (c instanceof Container) {
            for (Component child : ((Container) c).getComponents()) {
                attachClick(child, action);
            }
        }
    }

    /**
     * Money Summary card: income, expenses, savings, a bigger donut
     * chart with percentages, a "Spending by Category" bar chart
     * (when the user has logged expenses in more than one
     * category), and the insight message. Reworked to fill the
     * card properly instead of leaving a lot of empty space around
     * one small, plain pie chart.
     */
    private RoundedPanel buildMoneySummaryCard(User user) {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        FinanceService.MoneySummary summary = financeService.getMoneySummary(user.getUserId());

        card.add(cardLabel("MONEY SUMMARY"));
        card.add(Box.createVerticalStrut(14));

        // Numbers on the left, bigger donut chart + % legend on the right
        JPanel contentRow = new JPanel();
        contentRow.setLayout(new BoxLayout(contentRow, BoxLayout.X_AXIS));
        contentRow.setOpaque(false);
        contentRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel numbersColumn = new JPanel();
        numbersColumn.setLayout(new BoxLayout(numbersColumn, BoxLayout.Y_AXIS));
        numbersColumn.setOpaque(false);
        numbersColumn.add(summaryRow("Income", summary.income, UITheme.TEXT_DARK));
        numbersColumn.add(summaryRow("Expenses", summary.totalExpenses, UITheme.TEXT_DARK));
        numbersColumn.add(summaryRow("Savings", summary.savings, UITheme.SUCCESS_GREEN));

        // Multi-slice pie: Savings + one slice PER expense category,
        // instead of a flat 2-value Expenses-vs-Savings split. This
        // uses real, varied data - the chart actually looks
        // different depending on what the user has logged, rather
        // than always being the same two-value shape.
        List<CategoryTotal> categoryTotalsForChart = expenseDAO.getCategoryTotals(user.getUserId());
        List<PieChartPanel.Slice> slices = new ArrayList<>();
        slices.add(new PieChartPanel.Slice("Savings", Math.max(0, summary.savings), UITheme.SUCCESS_GREEN));
        Color[] categoryColors = {
                UITheme.PRIMARY_ACCENT, Color.decode("#F59E0B"), Color.decode("#2563EB"),
                Color.decode("#7C3AED"), Color.decode("#DB2777"), Color.decode("#0D9488")
        };
        for (int i = 0; i < categoryTotalsForChart.size(); i++) {
            CategoryTotal ct = categoryTotalsForChart.get(i);
            slices.add(new PieChartPanel.Slice(ct.category, ct.total, categoryColors[i % categoryColors.length]));
        }

        double totalForPercent = Math.max(0, summary.savings);
        for (CategoryTotal ct : categoryTotalsForChart) totalForPercent += ct.total;

        // Dark chart panel (inspired by the reference Money Manager
        // app): a dark rounded block with bright multi-colored
        // slices and a light legend with percentages. Only the
        // chart sits on dark - the rest of the card stays white.
        Color darkPanel = Color.decode("#111111");
        RoundedPanel chartColumn = new RoundedPanel(darkPanel, 16, false);
        chartColumn.setLayout(new BoxLayout(chartColumn, BoxLayout.X_AXIS));
        chartColumn.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 18));
        chartColumn.setAlignmentY(Component.CENTER_ALIGNMENT);

        PieChartPanel pieChart = new PieChartPanel(slices, darkPanel);
        pieChart.setAlignmentY(Component.CENTER_ALIGNMENT);
        chartColumn.add(pieChart);
        chartColumn.add(Box.createHorizontalStrut(18));

        JPanel legendColumn = new JPanel();
        legendColumn.setLayout(new BoxLayout(legendColumn, BoxLayout.Y_AXIS));
        legendColumn.setOpaque(false);
        legendColumn.setAlignmentY(Component.CENTER_ALIGNMENT);
        for (int i = 0; i < slices.size(); i++) {
            PieChartPanel.Slice slice = slices.get(i);
            int pct = totalForPercent > 0 ? (int) Math.round((slice.value / totalForPercent) * 100) : 0;
            JPanel legend = PieChartPanel.legendRow(slice.label + "  " + pct + "%", slice.color, Color.WHITE);
            legendColumn.add(legend);
            if (i < slices.size() - 1) legendColumn.add(Box.createVerticalStrut(7));
        }
        chartColumn.add(legendColumn);

        contentRow.add(numbersColumn);
        contentRow.add(Box.createHorizontalGlue());
        contentRow.add(chartColumn);

        card.add(contentRow);

        // Spending by Category - fills the empty space below with
        // something genuinely useful, not just decoration.
        List<CategoryTotal> categoryTotals = categoryTotalsForChart;
        if (!categoryTotals.isEmpty()) {
            card.add(Box.createVerticalStrut(18));
            JPanel categoryHeader = UITheme.emojiTitle("\uD83D\uDCCA", "SPENDING BY CATEGORY",
                    UITheme.FONT_SMALL, UITheme.TEXT_SECONDARY);
            card.add(categoryHeader);
            card.add(Box.createVerticalStrut(8));

            List<BarChartPanel.Bar> bars = new ArrayList<>();
            for (CategoryTotal ct : categoryTotals) {
                bars.add(new BarChartPanel.Bar(ct.category, ct.total));
            }
            BarChartPanel barChart = new BarChartPanel(bars);
            barChart.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.add(barChart);
        }

        card.add(Box.createVerticalStrut(14));

        JLabel insight = new JLabel(summary.insightMessage);
        insight.setFont(UITheme.FONT_BODY);
        insight.setForeground(UITheme.TEXT_SECONDARY);
        card.add(insight);

        return card;
    }

    private JPanel summaryRow(String label, double amount, Color amountColor) {
        JPanel row = new JPanel();
        row.setLayout(new BoxLayout(row, BoxLayout.Y_AXIS));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JLabel top = new JLabel(label);
        top.setFont(UITheme.FONT_SMALL);
        top.setForeground(UITheme.TEXT_SECONDARY);
        top.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bottom = new JLabel("\u20B9" + formatAmount(amount));
        bottom.setFont(UITheme.FONT_SUBHEADING);
        bottom.setForeground(amountColor);
        bottom.setAlignmentX(Component.LEFT_ALIGNMENT);

        row.add(top);
        row.add(bottom);
        return row;
    }

    // ------------------------------------------------------------
    // Add Expense / Add Goal dialogs
    // ------------------------------------------------------------

    /**
     * Opens a simple input dialog for a new expense. Enforces
     * TIER 1 validation (amount must be a positive number) before
     * calling the DAO - matching Section 7.2 of the project report.
     */
    private void openAddExpenseDialog(User user) {
        JTextField categoryField = new JTextField();
        JTextField amountField = new JTextField();

        JPanel form = new JPanel(new GridLayout(2, 2, 8, 8));
        form.add(new JLabel("Category:"));
        form.add(categoryField);
        form.add(new JLabel("Amount:"));
        form.add(amountField);

        int result = JOptionPane.showConfirmDialog(this, form, "Add Expense",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result != JOptionPane.OK_OPTION) return;

        String category = categoryField.getText().trim();
        double amount;
        try {
            amount = Double.parseDouble(amountField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Amount must be a number.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validation: amount can never be zero or negative (same
        // rule as the Smart Canteen quantity button).
        if (category.isEmpty() || amount <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Category is required and amount must be greater than 0.",
                    "Invalid Input", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Expense expense = new Expense(user.getUserId(), category, amount, LocalDate.now());
        expenseDAO.addExpense(expense);
        refreshDashboard();
    }

    /**
     * Add Goal: pick a template (icon + name, like "Some things
     * people save for" in the reference) or just type your own
     * name, then fill in target, optional amount already saved, and
     * an optional target date. Validation: name required, target > 0,
     * saved >= 0, date (if given) must be valid and not in the past.
     * The dialog re-opens with your input kept if something is invalid.
     */
    private void openAddGoalDialog(User user) {
        JTextField nameField = new JTextField();
        JTextField targetField = new JTextField();
        JTextField savedField = new JTextField("0");
        JTextField dateField = new JTextField();

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        JLabel prompt = new JLabel("What are you saving for?");
        prompt.setFont(UITheme.FONT_SUBHEADING);
        prompt.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(prompt);
        form.add(Box.createVerticalStrut(10));

        String[] templates = {"New Vehicle", "New Home", "Holiday Trip", "Education",
                "Emergency Fund", "Laptop", "Phone", "Party"};
        JPanel chips = new JPanel(new GridLayout(4, 2, 8, 8));
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (String template : templates) {
            chips.add(buildTemplateChip(template, nameField));
        }
        form.add(chips);
        form.add(Box.createVerticalStrut(12));

        JPanel fields = new JPanel(new GridLayout(4, 2, 8, 8));
        fields.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(new JLabel("Goal name:"));
        fields.add(nameField);
        fields.add(new JLabel("Target amount (\u20B9):"));
        fields.add(targetField);
        fields.add(new JLabel("Saved already (\u20B9):"));
        fields.add(savedField);
        fields.add(new JLabel("Target date (dd/MM/yyyy, optional):"));
        fields.add(dateField);
        form.add(fields);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form, "New Goal",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            String goalName = nameField.getText().trim();
            double target;
            double saved;
            try {
                target = Double.parseDouble(targetField.getText().trim());
                String savedText = savedField.getText().trim();
                saved = savedText.isEmpty() ? 0 : Double.parseDouble(savedText);
            } catch (NumberFormatException ex) {
                showInvalid("Target and saved amounts must be numbers.");
                continue;
            }

            if (goalName.isEmpty() || target <= 0) {
                showInvalid("Goal name is required and target must be greater than 0.");
                continue;
            }
            if (saved < 0) {
                showInvalid("Saved amount cannot be negative.");
                continue;
            }

            LocalDate targetDate = null;
            String dateText = dateField.getText().trim();
            if (!dateText.isEmpty()) {
                try {
                    targetDate = LocalDate.parse(dateText,
                            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                } catch (java.time.format.DateTimeParseException ex) {
                    showInvalid("Please enter the date like 23/10/2026, or leave it blank.");
                    continue;
                }
                if (targetDate.isBefore(LocalDate.now())) {
                    showInvalid("Target date cannot be in the past.");
                    continue;
                }
            }

            goalDAO.addGoal(new Goal(user.getUserId(), goalName, target, saved, targetDate));
            refreshDashboard();
            return;
        }
    }

    private void showInvalid(String message) {
        JOptionPane.showMessageDialog(this, message, "Invalid Input", JOptionPane.ERROR_MESSAGE);
    }

    /** One tappable template (icon + name) in the Add Goal dialog - clicking it fills the name field. */
    private JPanel buildTemplateChip(String name, JTextField nameField) {
        RoundedPanel chip = new RoundedPanel(UITheme.CARD, 10, true);
        chip.setLayout(new BorderLayout());
        chip.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        chip.add(UITheme.emojiTitle(IconHelper.goalIcon(name), name,
                UITheme.FONT_SMALL, UITheme.TEXT_DARK), BorderLayout.CENTER);
        attachClick(chip, () -> nameField.setText(name));
        return chip;
    }

    // ------------------------------------------------------------
    // Small formatting helpers
    // ------------------------------------------------------------
    private JLabel cardLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SMALL);
        label.setForeground(UITheme.TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JLabel amountLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 26));
        label.setForeground(color);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private String formatAmount(double amount) {
        return String.format("%,.0f", amount);
    }
}
