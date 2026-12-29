package financebuddy.service;

import financebuddy.dao.GoalDAO;
import financebuddy.model.Goal;

import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Decides what the Coach screen shows: the list of learning topics,
 *  the trending topics, and (with simple if-else) which lesson fits the
 *  user's goal, e.g. goal "Laptop" -> "Saving for a Big Purchase".
 *  No AI - just if-else rules.
 * ===========================================================
 */
/**
 * CoachService
 * -------------------------------------------------------------
 * This is the "brain" behind the Coach module - the feature that
 * makes Finance Buddy more than just an expense tracker.
 *
 * It decides WHAT to recommend, but like FinanceService, it has
 * no idea how that recommendation will be displayed. The UI asks
 * this class a question ("what should I recommend?") and gets a
 * plain String or List back.
 * -------------------------------------------------------------
 */
public class CoachService {

    private final GoalDAO goalDAO;

    // Recommended Learning topics - deliberately just clean names,
    // no explanatory one-liners. The UI styles these with spacing/
    // typography/accent color rather than text, per design review.
    private static final String[] LEARNING_PATH = {
            "Budgeting",
            "Saving",
            "Goal Planning",
            "Emergency Fund",
            "Investment"
    };

    /**
     * TrendingTopic
     * Deliberately just a title - Trending is "topic + link", no
     * one-liner explanation (that would compete with the
     * personalized parts of the dashboard, per design review).
     */
    public static class TrendingTopic {
        public final String title;

        public TrendingTopic(String title) {
            this.title = title;
        }
    }

    // Topics we manually mark as "trending" - no live news API
    // needed, matching the project's "keep it simple" philosophy.
    private static final TrendingTopic[] TRENDING_TOPICS = {
            new TrendingTopic("How UPI changed everyday payments"),
            new TrendingTopic("What is an index fund?"),
            new TrendingTopic("Why emergency funds matter"),
            new TrendingTopic("Digital payments & your data")
    };

    public CoachService() {
        this.goalDAO = new GoalDAO();
    }

    /**
     * Looks at a user's goals and recommends a lesson based on the
     * FIRST goal they've set (simplest version - a later version
     * could consider all goals, or let the user pick one).
     *
     * This is plain if-else logic, exactly as planned - no AI
     * required for this part of Coach.
     */
    public String recommendLesson(int userId) {
        List<Goal> goals = goalDAO.getGoalsByUser(userId);

        if (goals.isEmpty()) {
            // No goal set yet - recommend the very first topic in
            // the learning path instead of guessing.
            return "Budgeting Basics";
        }

        String goalName = goals.get(0).getGoalName();
        return recommendLessonForGoalName(goalName);
    }

    /**
     * The actual if-else recommendation rules, separated into its
     * own method so it can be tested directly with a plain String
     * (no database needed) - e.g. recommendLessonForGoalName("Laptop").
     */
    public String recommendLessonForGoalName(String goalName) {
        if (goalName == null) {
            return "Budgeting Basics";
        }

        String goal = goalName.toLowerCase();

        if (goal.contains("emergency")) {
            return "Emergency Funds";
        } else if (goal.contains("invest")) {
            return "Investing Basics";
        } else if (goal.contains("laptop") || goal.contains("phone")
                || goal.contains("trip") || goal.contains("course")) {
            return "Saving for a Big Purchase";
        } else {
            // Default fallback for any goal we don't specifically
            // recognize yet (e.g. "Bike", "Camera").
            return "Saving for a Big Purchase";
        }
    }

    /**
     * Returns the fixed learning path shown in the Coach's
     * "Your Learning Path" card.
     */
    public String[] getLearningPath() {
        return LEARNING_PATH;
    }

    /**
     * Returns the manually-curated trending topics (title + why
     * it matters right now).
     */
    public TrendingTopic[] getTrendingTopics() {
        return TRENDING_TOPICS;
    }
}
