package financebuddy.ui.components;

import java.awt.Color;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Picks an emoji icon and a color for a goal/expense using simple
 *  if-else on the name (name contains "phone" -> phone emoji). The color
 *  comes from the name's hash code, so the same goal always gets the
 *  same color without needing to store it in the database.
 * ===========================================================
 */
/**
 * IconHelper
 * -------------------------------------------------------------
 * Picks a small emoji icon based on a goal name or expense
 * category, purely for visual variety on the Dashboard (the app
 * has no internet access to pull real images, so a matched emoji
 * is a lightweight way to make each row feel distinct instead of
 * a plain list of text). Plain if-else matching, same simple
 * style as CoachService's lesson recommendation logic.
 * -------------------------------------------------------------
 */
public class IconHelper {

    public static String goalIcon(String goalName) {
        if (goalName == null) return "\uD83C\uDFAF"; // 🎯
        String name = goalName.toLowerCase();

        if (name.contains("laptop") || name.contains("computer")) return "\uD83D\uDCBB"; // 💻
        if (name.contains("phone") || name.contains("mobile")) return "\uD83D\uDCF1";    // 📱
        if (name.contains("trip") || name.contains("travel") || name.contains("vacation")) return "\u2708\uFE0F"; // ✈️
        if (name.contains("course") || name.contains("study") || name.contains("class")) return "\uD83C\uDF93"; // 🎓
        if (name.contains("emergency")) return "\uD83D\uDEA8"; // 🚨
        if (name.contains("bike") || name.contains("cycle")) return "\uD83D\uDEB2"; // 🚲
        if (name.equals("car") || name.startsWith("car ") || name.contains(" car")) return "\uD83D\uDE97"; // 🚗
        if (name.contains("camera")) return "\uD83D\uDCF7"; // 📷
        if (name.contains("game") || name.contains("console")) return "\uD83C\uDFAE"; // 🎮
        if (name.contains("education") || name.contains("school") || name.contains("college")) return "\uD83C\uDF93"; // 🎓
        if (name.contains("vehicle")) return "\uD83D\uDE97"; // 🚗
        if (name.contains("home") || name.contains("house")) return "\uD83C\uDFE0"; // 🏠
        if (name.contains("party") || name.contains("wedding")) return "\uD83C\uDF89"; // 🎉
        if (name.contains("health")) return "\u2764\uFE0F"; // ❤️

        return "\uD83C\uDFAF"; // 🎯 default
    }

    public static String expenseIcon(String category) {
        if (category == null) return "\uD83D\uDCB8"; // 💸
        String cat = category.toLowerCase();

        if (cat.contains("food") || cat.contains("snack")) return "\uD83C\uDF54"; // 🍔
        if (cat.contains("travel") || cat.contains("transport") || cat.contains("bus")
                || cat.contains("cab") || cat.contains("auto")) return "\uD83D\uDE8C"; // 🚌
        if (cat.contains("shop")) return "\uD83D\uDED2"; // 🛒
        if (cat.contains("movie") || cat.contains("entertain") || cat.contains("fun")) return "\uD83C\uDFAC"; // 🎬
        if (cat.contains("book") || cat.contains("study") || cat.contains("course")) return "\uD83D\uDCDA"; // 📚
        if (cat.contains("subscription") || cat.contains("recharge")) return "\uD83D\uDCF2"; // 📲
        if (cat.contains("rent")) return "\uD83C\uDFE0"; // 🏠

        return "\uD83D\uDCB8"; // 💸 default
    }

    private static final Color[] GOAL_COLORS = {
            Color.decode("#DC2626"), Color.decode("#F59E0B"), Color.decode("#15803D"),
            Color.decode("#2563EB"), Color.decode("#7C3AED"), Color.decode("#DB2777"),
            Color.decode("#0D9488")
    };

    /**
     * Gives each goal its own color (like the goal colors in the
     * reference app) without needing a database column: the color
     * is derived from the goal name, so the same goal always gets
     * the same color every time.
     */
    public static Color goalColor(String goalName) {
        if (goalName == null) return GOAL_COLORS[0];
        int index = Math.abs(goalName.toLowerCase().hashCode()) % GOAL_COLORS.length;
        return GOAL_COLORS[index];
    }
}
