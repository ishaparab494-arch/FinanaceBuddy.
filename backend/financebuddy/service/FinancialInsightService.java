package financebuddy.service;

import java.time.LocalDate;
import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Holds a few short "money facts" for the Coach screen. It picks one
 *  based on the current month, and can step to the next one when the user
 *  clicks "More insights". No database needed.
 * ===========================================================
 */
/**
 * FinancialInsightService
 * -------------------------------------------------------------
 * Supplies the small "Did You Know?" style fact shown beside
 * Recommended Learning. These are deliberately NOT personalized
 * advice or actionable tips - just a short, interesting fact meant
 * to fill otherwise-empty space with something the user might
 * enjoy noticing, per the design review ("not every piece of the
 * dashboard needs to be actionable").
 *
 * Rotates by the current month, so the same fact doesn't show
 * every single time the page is visited, without needing any
 * database storage.
 * -------------------------------------------------------------
 */
public class FinancialInsightService {

    public static class Insight {
        public final String label;   // small eyebrow label, e.g. "MONEY FACT"
        public final String title;   // the strong, short hook line
        public final String body;    // 1-2 short supporting lines

        public Insight(String label, String title, String body) {
            this.label = label;
            this.title = title;
            this.body = body;
        }
    }

    private static final List<Insight> INSIGHTS = List.of(
            new Insight(
                    "MONEY FACT",
                    "Your \u20B950 daily spending can become \u20B918,250 a year.",
                    "Small expenses are easy to ignore because they don't feel significant individually."),
            new Insight(
                    "DID YOU KNOW?",
                    "Your first \u20B910,000 saved can matter more than your first \u20B91,00,000 earned.",
                    "It proves you can consistently keep money aside, not just bring it in."),
            new Insight(
                    "A SMALL MONEY LESSON",
                    "A student saved \u20B9500 a month without thinking much of it.",
                    "A year later, that \u20B96,000 became the start of their emergency fund."),
            new Insight(
                    "MONEY FACT",
                    "Saving first, then spending what's left, usually beats the reverse.",
                    "Most people who \"save whatever remains\" end up saving very little."),
            new Insight(
                    "DID YOU KNOW?",
                    "Breaking a big goal into monthly targets makes it far more achievable.",
                    "\u20B960,000 feels large - \u20B95,000 a month for a year feels doable."),
            new Insight(
                    "A SMALL MONEY LESSON",
                    "Financial freedom rarely starts with one big decision.",
                    "It usually starts quietly - spending less than you earn, consistently.")
    );

    /**
     * Picks one insight based on the current month, so it rotates
     * over time without needing to track what the user has already
     * seen.
     */
    public Insight getInsightForToday() {
        return INSIGHTS.get(todayIndex());
    }

    /** The list index getInsightForToday() currently resolves to - used as the starting point for cycling. */
    public int todayIndex() {
        return (LocalDate.now().getMonthValue() - 1) % INSIGHTS.size();
    }

    public int getInsightCount() {
        return INSIGHTS.size();
    }

    /** Fetches a specific insight by index, wrapping around - used by the "More insights →" cycling click. */
    public Insight getInsightAt(int index) {
        int wrapped = ((index % INSIGHTS.size()) + INSIGHTS.size()) % INSIGHTS.size();
        return INSIGHTS.get(wrapped);
    }
}
