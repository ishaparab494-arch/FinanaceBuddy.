package financebuddy.ui;

import financebuddy.model.Goal;
import financebuddy.model.User;
import financebuddy.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The ONE window of the app. Instead of opening a new window for each
 *  screen, it uses a CardLayout: think of a stack of cards where only ONE
 *  is visible at a time (Landing, Dashboard, Coach, Goal detail).
 *  showDashboard() / showCoach() / showGoalDetail() just flip to another card.
 *  It also remembers WHO is logged in (currentUser) for all screens.
 * ===========================================================
 */
/**
 * MainFrame
 * -------------------------------------------------------------
 * The single JFrame for the whole application. Instead of opening
 * a new window for each screen, it uses a CardLayout to swap
 * between LandingPanel, DashboardPanel, and CoachPanel inside the
 * same window - this is what makes navigation feel instant and
 * keeps the "one app, a few screens" feel from the design spec.
 *
 * This class also holds the currently logged-in User, since that
 * needs to be shared across Dashboard and Coach.
 * -------------------------------------------------------------
 */
public class MainFrame extends JFrame {

    private static final String CARD_LANDING = "LANDING";
    private static final String CARD_DASHBOARD = "DASHBOARD";
    private static final String CARD_COACH = "COACH";
    private static final String CARD_GOAL_DETAIL = "GOAL_DETAIL";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardContainer = new JPanel(cardLayout);

    private final LandingPanel landingPanel;
    private final DashboardPanel dashboardPanel;
    private final CoachPanel coachPanel;
    private final GoalDetailPanel goalDetailPanel;

    private User currentUser;

    public MainFrame() {
        setTitle("Finance Buddy — Learn, Track, Grow");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 700);
        setMinimumSize(new Dimension(700, 600));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BACKGROUND);

        landingPanel = new LandingPanel(this);
        dashboardPanel = new DashboardPanel(this);
        coachPanel = new CoachPanel(this);
        goalDetailPanel = new GoalDetailPanel(this);

        cardContainer.add(landingPanel, CARD_LANDING);
        cardContainer.add(dashboardPanel, CARD_DASHBOARD);
        cardContainer.add(coachPanel, CARD_COACH);
        cardContainer.add(goalDetailPanel, CARD_GOAL_DETAIL);

        add(cardContainer);
        cardLayout.show(cardContainer, CARD_LANDING);
    }

    public User getCurrentUser() {
        return currentUser;
    }

    /** Called by LandingPanel after a successful login or registration. */
    public void onLoginSuccess(User user) {
        this.currentUser = user;
        showDashboard();
    }

    public void showDashboard() {
        dashboardPanel.refreshDashboard();
        cardLayout.show(cardContainer, CARD_DASHBOARD);
    }

    public void showCoach() {
        coachPanel.refreshCoach();
        cardLayout.show(cardContainer, CARD_COACH);
    }

    /** Opens the detail screen for one goal (ring, Add saved amount, Set as reached, Delete). */
    public void showGoalDetail(Goal goal) {
        goalDetailPanel.showGoal(goal);
        cardLayout.show(cardContainer, CARD_GOAL_DETAIL);
    }
}
