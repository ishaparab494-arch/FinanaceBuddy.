package financebuddy.ui;

import financebuddy.model.QuizQuestion;
import financebuddy.model.User;
import financebuddy.service.CoachService;
import financebuddy.service.FinancialInsightService;
import financebuddy.service.QuizService;
import financebuddy.ui.components.LinkLabel;
import financebuddy.ui.components.RoundedButton;
import financebuddy.ui.components.RoundedPanel;
import financebuddy.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The Coach screen: Recommended Learning, a small money-fact card,
 *  Trending topics, and the 10-question quiz. The quiz keeps two numbers:
 *  quizIndex (which question we're on) and quizScore (correct so far).
 *  After question 10 it shows the final score.
 * ===========================================================
 */
/**
 * CoachPanel
 * -------------------------------------------------------------
 * The Coach screen: Recommended Learning (+ a small Financial
 * Insight card beside it), Trending topics, and the Quick Finance
 * Quiz (a proper 10-question session, not an endless loop).
 * -------------------------------------------------------------
 */
public class CoachPanel extends JPanel {

    private final MainFrame mainFrame;
    private final CoachService coachService = new CoachService();
    private final QuizService quizService = new QuizService();
    private final FinancialInsightService insightService = new FinancialInsightService();

    private JPanel contentPanel;
    private RoundedPanel quizCard;

    private int quizIndex = 0;
    private int quizScore = 0;
    private QuizQuestion currentQuestion;
    private JRadioButton[] optionButtons;
    private ButtonGroup quizOptionsGroup;
    private JLabel quizResultLabel;
    private JButton submitButton;
    private JButton nextButton;

    public CoachPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);

        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(UITheme.BACKGROUND);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        scrollPane.setViewportView(contentPanel);
        add(scrollPane, BorderLayout.CENTER);
    }

    /** Rebuilds the Coach screen for the current user. Called each time it's opened. */
    public void refreshCoach() {
        contentPanel.removeAll();

        User user = mainFrame.getCurrentUser();
        if (user == null) return;

        quizService.startSession();
        quizIndex = 0;
        quizScore = 0;

        quizCard = new RoundedPanel(UITheme.CARD);
        quizCard.setLayout(new BoxLayout(quizCard, BoxLayout.Y_AXIS));
        quizCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        quizCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        loadQuestionIntoCard();

        contentPanel.add(buildBackRow());
        contentPanel.add(Box.createVerticalStrut(16));
        contentPanel.add(buildLearningRow(user));
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(buildTrendingCard());
        contentPanel.add(Box.createVerticalStrut(20));
        contentPanel.add(quizCard);

        contentPanel.revalidate();
        contentPanel.repaint();
    }

    private JPanel buildBackRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton backButton = new RoundedButton("\u2190 Back to Dashboard", UITheme.TEXT_SECONDARY);
        backButton.addActionListener(e -> mainFrame.showDashboard());
        row.add(backButton);
        return row;
    }

    // ------------------------------------------------------------
    // Recommended Learning + Financial Insight (side by side)
    // ------------------------------------------------------------

    /**
     * Side-by-side row using GridBagLayout with weighted columns
     * (62/38) instead of a fixed-pixel-width EAST panel. A fixed
     * width meant the Financial Insight card could run past the
     * window's right edge and get clipped at smaller window sizes;
     * weighted columns scale with the actual window width instead,
     * so neither card is ever cut off.
     */
    private JPanel buildLearningRow(User user) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints left = new GridBagConstraints();
        left.gridx = 0;
        left.weightx = 0.62;
        left.fill = GridBagConstraints.BOTH;
        left.insets = new Insets(0, 0, 0, 16);

        GridBagConstraints right = new GridBagConstraints();
        right.gridx = 1;
        right.weightx = 0.38;
        right.fill = GridBagConstraints.BOTH;

        row.add(buildRecommendedLearningCard(), left);
        row.add(buildFinancialInsightCard(), right);
        return row;
    }

    /**
     * Recommended Learning: just clean topic names - no one-liners,
     * no bullets, no underline. Each topic IS the link (clicking
     * the name itself opens it), styled with spacing, a subtle
     * accent chevron, and a hover color change instead of an
     * underline to signal it's clickable.
     */
    private RoundedPanel buildRecommendedLearningCard() {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JLabel title = new JLabel("Recommended Learning");
        title.setFont(UITheme.FONT_SUBHEADING);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(14));

        String[] topics = coachService.getLearningPath();
        for (int i = 0; i < topics.length; i++) {
            String topic = topics[i];

            JPanel topicRow = new JPanel();
            topicRow.setLayout(new BoxLayout(topicRow, BoxLayout.X_AXIS));
            topicRow.setOpaque(false);
            topicRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel chevron = new JLabel("\u203A"); // › - subtle accent marker instead of a bullet dot
            chevron.setFont(new Font("Arial", Font.BOLD, 15));
            chevron.setForeground(UITheme.PRIMARY_ACCENT);

            LinkLabel topicLink = new LinkLabel(topic,
                    LinkLabel.youtubeSearchUrl(topic + " finance basics India"),
                    new Font("Arial", Font.BOLD, 16), false);

            topicRow.add(chevron);
            topicRow.add(Box.createHorizontalStrut(8));
            topicRow.add(topicLink);
            card.add(topicRow);

            if (i < topics.length - 1) {
                card.add(Box.createVerticalStrut(12));
            }
        }

        return card;
    }

    /**
     * Financial Insight: a small "Did You Know?" style card that
     * fills the empty space beside Recommended Learning - not
     * personalized, not actionable, just an interesting fact.
     * Clicking "More insights →" cycles to the next one in place.
     */
    private RoundedPanel buildFinancialInsightCard() {
        RoundedPanel card = new RoundedPanel(UITheme.INSIGHT_BACKGROUND, UITheme.CARD_RADIUS, false);
        card.setLayout(new BorderLayout());
        // No fixed pixel width anymore - GridBagLayout's weightx in
        // buildLearningRow() now controls its share of the row, so
        // it scales with the window instead of risking clipping.

        // Thin accent stripe on the left edge
        JPanel accentStripe = new JPanel();
        accentStripe.setBackground(UITheme.PRIMARY_ACCENT);
        accentStripe.setPreferredSize(new Dimension(4, 0));
        card.add(accentStripe, BorderLayout.WEST);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(BorderFactory.createEmptyBorder(18, 16, 18, 16));

        int[] insightIndex = { insightService.todayIndex() };
        FinancialInsightService.Insight current = insightService.getInsightAt(insightIndex[0]);

        JLabel label = new JLabel(current.label);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(UITheme.PRIMARY_ACCENT);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel("<html><body style='width:180px'>" + current.title + "</body></html>");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 15));
        titleLabel.setForeground(UITheme.TEXT_DARK);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel bodyLabel = new JLabel("<html><body style='width:180px'>" + current.body + "</body></html>");
        bodyLabel.setFont(UITheme.FONT_SMALL);
        bodyLabel.setForeground(UITheme.TEXT_SECONDARY);
        bodyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Plain clickable label, NOT a LinkLabel - this cycles the
        // insight in place rather than opening a browser, so it
        // shouldn't carry LinkLabel's built-in "open a URL" click
        // behavior at all.
        JLabel moreLink = new JLabel("More insights \u2192");
        moreLink.setFont(UITheme.FONT_SMALL);
        moreLink.setForeground(UITheme.PRIMARY_ACCENT);
        moreLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        moreLink.setAlignmentX(Component.LEFT_ALIGNMENT);

        content.add(label);
        content.add(Box.createVerticalStrut(8));
        content.add(titleLabel);
        content.add(Box.createVerticalStrut(8));
        content.add(bodyLabel);
        content.add(Box.createVerticalStrut(10));
        content.add(moreLink);

        // Clicking "More insights" cycles to the next fact in
        // place rather than opening a browser - this is just an
        // in-app rotation, not an external link.
        moreLink.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                insightIndex[0] = (insightIndex[0] + 1) % insightService.getInsightCount();
                FinancialInsightService.Insight next = insightService.getInsightAt(insightIndex[0]);
                label.setText(next.label);
                titleLabel.setText("<html><body style='width:180px'>" + next.title + "</body></html>");
                bodyLabel.setText("<html><body style='width:180px'>" + next.body + "</body></html>");
                card.revalidate();
                card.repaint();
            }
        });

        card.add(content, BorderLayout.CENTER);
        return card;
    }

    // ------------------------------------------------------------
    // Trending
    // ------------------------------------------------------------

    /** Trending: topic + "→ Watch" link only - no one-liners, so it doesn't compete with personalized content. */
    private RoundedPanel buildTrendingCard() {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel title = new JLabel("Trending");
        title.setFont(UITheme.FONT_SUBHEADING);
        title.setForeground(UITheme.TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(12));

        CoachService.TrendingTopic[] topics = coachService.getTrendingTopics();
        for (int i = 0; i < topics.length; i++) {
            CoachService.TrendingTopic topic = topics[i];

            JPanel topicRow = new JPanel();
            topicRow.setLayout(new BoxLayout(topicRow, BoxLayout.X_AXIS));
            topicRow.setOpaque(false);
            topicRow.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel dash = new JLabel("\u2013  ");
            dash.setFont(UITheme.FONT_BODY);
            dash.setForeground(UITheme.TEXT_DARK);

            JLabel topicLabel = new JLabel(topic.title);
            topicLabel.setFont(UITheme.FONT_BODY);
            topicLabel.setForeground(UITheme.TEXT_DARK);

            LinkLabel watchLink = new LinkLabel("\u2192 Watch",
                    LinkLabel.youtubeSearchUrl(topic.title));

            topicRow.add(dash);
            topicRow.add(topicLabel);
            topicRow.add(Box.createHorizontalStrut(10));
            topicRow.add(watchLink);
            card.add(topicRow);

            if (i < topics.length - 1) {
                card.add(Box.createVerticalStrut(10));
            }
        }

        return card;
    }

    // ------------------------------------------------------------
    // Quiz - a proper 10-question session with a final score
    // ------------------------------------------------------------

    /** Fills quizCard with either the current question or, once all are answered, a final score screen. */
    private void loadQuestionIntoCard() {
        quizCard.removeAll();

        int total = quizService.getSessionSize();

        if (quizIndex >= total) {
            showQuizComplete(total);
            return;
        }

        JLabel header = new JLabel("Quick Finance Quiz  \u2022  Question " + (quizIndex + 1) + " of " + total);
        header.setFont(UITheme.FONT_SUBHEADING);
        header.setForeground(UITheme.TEXT_DARK);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        quizCard.add(header);
        quizCard.add(Box.createVerticalStrut(10));

        currentQuestion = quizService.getQuestion(quizIndex);

        JLabel questionLabel = new JLabel("<html><body style='width:320px'>"
                + currentQuestion.getQuestionText() + "</body></html>");
        questionLabel.setFont(UITheme.FONT_BODY);
        questionLabel.setForeground(UITheme.TEXT_DARK);
        questionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        quizCard.add(questionLabel);
        quizCard.add(Box.createVerticalStrut(10));

        quizOptionsGroup = new ButtonGroup();
        String[] options = currentQuestion.getOptions();
        optionButtons = new JRadioButton[options.length];

        for (int i = 0; i < options.length; i++) {
            optionButtons[i] = new JRadioButton(options[i]);
            optionButtons[i].setOpaque(false);
            optionButtons[i].setFont(UITheme.FONT_BODY);
            optionButtons[i].setAlignmentX(Component.LEFT_ALIGNMENT);
            quizOptionsGroup.add(optionButtons[i]);
            quizCard.add(optionButtons[i]);
        }

        quizCard.add(Box.createVerticalStrut(10));

        quizResultLabel = new JLabel(" ");
        quizResultLabel.setFont(new Font("Arial", Font.BOLD, 14));
        quizResultLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        quizCard.add(quizResultLabel);
        quizCard.add(Box.createVerticalStrut(10));

        JPanel buttonRow = new JPanel();
        buttonRow.setLayout(new BoxLayout(buttonRow, BoxLayout.X_AXIS));
        buttonRow.setOpaque(false);
        buttonRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        submitButton = new RoundedButton("Submit", UITheme.PRIMARY_ACCENT);
        submitButton.addActionListener(this::handleSubmit);

        nextButton = new RoundedButton(
                quizIndex == total - 1 ? "Finish" : "Next Question", UITheme.TEXT_SECONDARY);
        nextButton.setVisible(false);
        nextButton.addActionListener(e -> {
            quizIndex++;
            loadQuestionIntoCard();
            quizCard.revalidate();
            quizCard.repaint();
        });

        buttonRow.add(submitButton);
        buttonRow.add(Box.createHorizontalStrut(10));
        buttonRow.add(nextButton);
        quizCard.add(buttonRow);
    }

    private void handleSubmit(java.awt.event.ActionEvent e) {
        int selectedIndex = -1;
        for (int i = 0; i < optionButtons.length; i++) {
            if (optionButtons[i].isSelected()) {
                selectedIndex = i;
                break;
            }
        }

        if (selectedIndex == -1) {
            quizResultLabel.setForeground(UITheme.ERROR_RED);
            quizResultLabel.setText("Please select an answer first.");
            quizCard.revalidate();
            quizCard.repaint();
            return;
        }

        // Compare the chosen option with the correct one; add 1 to the score if right
        if (currentQuestion.isCorrect(selectedIndex)) {
            quizScore++;
            quizResultLabel.setForeground(UITheme.SUCCESS_GREEN);
            quizResultLabel.setText("<html>Correct! <span style='font-family:Segoe UI Emoji'>"
                    + "\uD83C\uDF89</span></html>");
        } else {
            quizResultLabel.setForeground(UITheme.ERROR_RED);
            quizResultLabel.setText("Not quite! The correct answer is: "
                    + currentQuestion.getCorrectAnswerText());
        }

        for (JRadioButton option : optionButtons) {
            option.setEnabled(false);
        }
        submitButton.setEnabled(false);
        nextButton.setVisible(true);

        quizCard.revalidate();
        quizCard.repaint();
    }

    /** Shown once all questions in the session are answered - a real ending, not an infinite loop. */
    private void showQuizComplete(int total) {
        JLabel header = new JLabel("Quiz Complete!");
        header.setFont(UITheme.FONT_SUBHEADING);
        header.setForeground(UITheme.TEXT_DARK);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel scoreLabel = new JLabel("You scored " + quizScore + " / " + total);
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 22));
        scoreLabel.setForeground(quizScore >= total / 2 ? UITheme.SUCCESS_GREEN : UITheme.PRIMARY_ACCENT);
        scoreLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel comeBack = new JLabel("Come back again soon for another round.");
        comeBack.setFont(UITheme.FONT_SMALL);
        comeBack.setForeground(UITheme.TEXT_SECONDARY);
        comeBack.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton retakeButton = new RoundedButton("Retake Quiz", UITheme.TEXT_SECONDARY);
        retakeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        retakeButton.addActionListener(e -> {
            quizService.startSession();
            quizIndex = 0;
            quizScore = 0;
            loadQuestionIntoCard();
            quizCard.revalidate();
            quizCard.repaint();
        });

        quizCard.add(header);
        quizCard.add(Box.createVerticalStrut(10));
        quizCard.add(scoreLabel);
        quizCard.add(Box.createVerticalStrut(6));
        quizCard.add(comeBack);
        quizCard.add(Box.createVerticalStrut(14));
        quizCard.add(retakeButton);
    }
}
