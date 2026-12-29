package financebuddy.service;

import financebuddy.model.QuizQuestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Holds the quiz questions. startSession() shuffles them and keeps 10.
 *  The Coach screen then asks for question 0, 1, 2 ... one at a time, so
 *  the quiz has a real end (and a score) instead of repeating forever.
 * ===========================================================
 */
/**
 * QuizService
 * -------------------------------------------------------------
 * Supplies questions for the Coach's Quick Finance Quiz as a
 * proper SESSION: up to 10 questions, shuffled, that ends with a
 * score - not an endless "Next Question" loop. Call startSession()
 * once when the Coach page opens, then step through it with
 * getQuestion(index) / getSessionSize().
 *
 * NOTE: this caps a session at 10 questions, but does not yet
 * remember that the user already took today's quiz if they leave
 * Coach and come back (or restart the app) - that would need a
 * small database table to persist "last completed date" per user.
 * Easy to add later if wanted; flagging it here rather than
 * silently pretending it already resets once a day.
 * -------------------------------------------------------------
 */
public class QuizService {

    private static final int SESSION_SIZE = 10;

    private final List<QuizQuestion> allQuestions;
    private List<QuizQuestion> currentSession;

    public QuizService() {
        allQuestions = new ArrayList<>();
        loadQuestions();
    }

    /** Hardcoded starter question bank - 10 questions covering the core topics. */
    private void loadQuestions() {
        allQuestions.add(new QuizQuestion(
                "What is an emergency fund?",
                new String[]{
                        "Money kept only for shopping",
                        "Money kept for unexpected expenses",
                        "Money used for investments",
                        "Money borrowed from friends"
                }, 1));

        allQuestions.add(new QuizQuestion(
                "What does \"budgeting\" mean?",
                new String[]{
                        "Spending all your money quickly",
                        "Planning how you will spend and save your money",
                        "Borrowing money from a bank",
                        "Investing in the stock market"
                }, 1));

        allQuestions.add(new QuizQuestion(
                "If your savings rate is 30%, what does that mean?",
                new String[]{
                        "You spent 30% more than you earned",
                        "You saved 30% of your income",
                        "You owe 30% interest",
                        "You have 30 savings goals"
                }, 1));

        allQuestions.add(new QuizQuestion(
                "What is a \"goal\" in personal finance?",
                new String[]{
                        "A football term",
                        "A specific savings target you're working toward",
                        "A type of loan",
                        "A bank account type"
                }, 1));

        allQuestions.add(new QuizQuestion(
                "Which is generally the safest place for an emergency fund?",
                new String[]{
                        "Stocks",
                        "Cryptocurrency",
                        "A savings account you can access quickly",
                        "Lent out to a friend"
                }, 2));

        allQuestions.add(new QuizQuestion(
                "What does \"investing\" mean?",
                new String[]{
                        "Spending money on daily needs",
                        "Putting money into something with the goal of growing it over time",
                        "Keeping all your cash at home",
                        "Giving money away"
                }, 1));

        allQuestions.add(new QuizQuestion(
                "Why break a big goal (like a laptop) into monthly targets?",
                new String[]{
                        "It makes the goal feel impossible",
                        "It's required by banks",
                        "It makes a large amount feel manageable and trackable",
                        "It has no real benefit"
                }, 2));

        allQuestions.add(new QuizQuestion(
                "What's a reasonable first step before investing?",
                new String[]{
                        "Investing your entire income immediately",
                        "Having some savings / an emergency fund first",
                        "Taking a loan to invest",
                        "Skipping budgeting entirely"
                }, 1));

        allQuestions.add(new QuizQuestion(
                "What is a common sign of an online payment scam?",
                new String[]{
                        "A request to verify your OTP or PIN urgently",
                        "A receipt after a purchase",
                        "A bank statement",
                        "A budgeting app reminder"
                }, 0));

        allQuestions.add(new QuizQuestion(
                "What does \"saving first, spending what remains\" mean?",
                new String[]{
                        "Spend everything, save whatever's left (usually nothing)",
                        "Set aside savings as soon as you're paid, then budget the rest",
                        "Only save once a year",
                        "Borrow to spend, save later"
                }, 1));
    }

    /**
     * Starts a fresh quiz session: shuffles the question bank and
     * keeps up to SESSION_SIZE of them. Call this once when the
     * Coach page opens (or when the user wants to retake it).
     */
    public void startSession() {
        currentSession = new ArrayList<>(allQuestions);
        Collections.shuffle(currentSession);
        if (currentSession.size() > SESSION_SIZE) {
            currentSession = currentSession.subList(0, SESSION_SIZE);
        }
    }

    public int getSessionSize() {
        return currentSession == null ? 0 : currentSession.size();
    }

    public QuizQuestion getQuestion(int index) {
        return currentSession.get(index);
    }
}
