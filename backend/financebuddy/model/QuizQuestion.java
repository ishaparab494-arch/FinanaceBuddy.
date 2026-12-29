package financebuddy.model;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  One quiz question: the question text, 4 options, and which option
 *  number is correct. isCorrect(n) tells us if the user's choice is right.
 * ===========================================================
 */
/**
 * QuizQuestion
 * -------------------------------------------------------------
 * One multiple-choice question for the Coach's "Quick Finance
 * Quiz" feature. Kept intentionally simple: 4 options, 1 correct
 * answer - matching the spec's "one question at a time, no huge
 * examination system" requirement.
 * -------------------------------------------------------------
 */
public class QuizQuestion {

    private final String questionText;
    private final String[] options;      // always length 4: A, B, C, D
    private final int correctOptionIndex; // 0 = A, 1 = B, 2 = C, 3 = D

    public QuizQuestion(String questionText, String[] options, int correctOptionIndex) {
        this.questionText = questionText;
        this.options = options;
        this.correctOptionIndex = correctOptionIndex;
    }

    public String getQuestionText() { return questionText; }
    public String[] getOptions() { return options; }

    /**
     * Checks whether the option the user picked (0-3) is correct.
     * The UI calls this after the user clicks "Submit".
     */
    public boolean isCorrect(int selectedOptionIndex) {
        return selectedOptionIndex == correctOptionIndex;
    }

    public String getCorrectAnswerText() {
        return options[correctOptionIndex];
    }
}
