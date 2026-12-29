package financebuddy.ui;

import financebuddy.model.User;
import financebuddy.service.UserAuthService;
import financebuddy.ui.components.RoundedButton;
import financebuddy.ui.components.RoundedPanel;
import financebuddy.ui.components.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  The first screen: Login and Register tabs. When a button is clicked
 *  it (1) reads the text fields, (2) checks them (blank? number? negative?),
 *  (3) hands valid data to UserAuthService, (4) shows an error or moves to
 *  the Dashboard. The screen never talks to the database directly.
 * ===========================================================
 */
/**
 * LandingPanel
 * -------------------------------------------------------------
 * The very first screen: Finance Buddy branding at the top, and
 * Login/Register combined on the same page (per the spec - NO
 * separate Welcome and Setup screens).
 *
 * A CardLayout inside this panel flips between the Login form and
 * the Register form when the user clicks the matching tab, without
 * needing a whole new screen.
 * -------------------------------------------------------------
 */
public class LandingPanel extends JPanel {

    private final MainFrame mainFrame;
    private final UserAuthService authService;

    private final CardLayout formSwitcher = new CardLayout();
    private final JPanel formContainer = new JPanel(formSwitcher);

    // Login form fields
    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    private JLabel loginErrorLabel;

    // Register form fields
    private JTextField regNameField;
    private JTextField regAgeField;
    private ButtonGroup earningStatusGroup;
    private JTextField regIncomeField;
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JLabel registerErrorLabel;

    public LandingPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        this.authService = new UserAuthService();

        setLayout(new BorderLayout());
        setBackground(UITheme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));

        add(buildBrandingSection(), BorderLayout.NORTH);
        add(buildFormSection(), BorderLayout.CENTER);
    }

    /** Top section: name + tagline, shown above the Login/Register card. */
    private JPanel buildBrandingSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 30, 0));

        JLabel title = new JLabel("FINANCE BUDDY");
        title.setFont(new Font("Arial", Font.BOLD, 30));
        title.setForeground(UITheme.PRIMARY_ACCENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("LEARN  •  TRACK  •  GROW");
        tagline.setFont(UITheme.FONT_SUBHEADING);
        tagline.setForeground(UITheme.TEXT_SECONDARY);
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(title);
        panel.add(Box.createVerticalStrut(6));
        panel.add(tagline);
        return panel;
    }

    /**
     * Center section: the white card holding Login/Register tabs + forms.
     *
     * IMPORTANT: this card is NOT given a fixed pixel size anymore.
     * Swing clips (and makes unclickable) anything that falls
     * outside a container's actual bounds - the original fixed
     * 420x420 size was too small for the full Register form, which
     * is why the password field, error message, and Create Account
     * button were effectively cut off and unreachable. Letting the
     * card size itself naturally to its content fixes that, and the
     * JScrollPane below is a safety net in case a future change
     * (e.g. a longer form) ever needs more room than the window has.
     */
    private JComponent buildFormSection() {
        RoundedPanel card = new RoundedPanel(UITheme.CARD);
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        card.add(buildTabRow(), BorderLayout.NORTH);

        formContainer.setOpaque(false);
        formContainer.add(buildLoginForm(), "LOGIN");
        formContainer.add(buildRegisterForm(), "REGISTER");
        card.add(formContainer, BorderLayout.CENTER);

        // Center the card on the page, inside a scroll pane so
        // nothing is ever clipped if the window is resized smaller
        // than the form's natural height.
        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setOpaque(false);
        cardWrapper.add(card);

        JScrollPane scrollPane = new JScrollPane(cardWrapper);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(UITheme.BACKGROUND);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scrollPane;
    }

    /** Simple "Login | Register" tab row at the top of the card. */
    private JPanel buildTabRow() {
        JPanel tabRow = new JPanel(new GridLayout(1, 2, 10, 0));
        tabRow.setOpaque(false);
        tabRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JButton loginTab = new RoundedButton("Login", UITheme.PRIMARY_ACCENT);
        JButton registerTab = new RoundedButton("Register", UITheme.TEXT_SECONDARY);

        loginTab.addActionListener(e -> formSwitcher.show(formContainer, "LOGIN"));
        registerTab.addActionListener(e -> formSwitcher.show(formContainer, "REGISTER"));

        tabRow.add(loginTab);
        tabRow.add(registerTab);
        return tabRow;
    }

    // ------------------------------------------------------------
    // LOGIN FORM
    // ------------------------------------------------------------
    private JPanel buildLoginForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        loginUsernameField = new JTextField();
        loginPasswordField = new JPasswordField();
        loginErrorLabel = new JLabel(" ");
        loginErrorLabel.setFont(UITheme.FONT_SMALL);
        loginErrorLabel.setForeground(UITheme.ERROR_RED);

        panel.add(formLabel("Username"));
        panel.add(styledField(loginUsernameField));
        panel.add(Box.createVerticalStrut(12));
        panel.add(formLabel("Password"));
        panel.add(styledField(loginPasswordField));
        panel.add(Box.createVerticalStrut(10));
        panel.add(loginErrorLabel);
        panel.add(Box.createVerticalStrut(10));

        JButton loginButton = new RoundedButton("LOGIN", UITheme.PRIMARY_ACCENT);
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.addActionListener(this::handleLogin);
        panel.add(loginButton);

        return panel;
    }

    /**
     * Handles the Login button click. Delegates the actual
     * "are these credentials correct, and should we lock the
     * user out" decision to UserAuthService - this method's job
     * is just to read the fields and update the UI based on the
     * result.
     */
    private void handleLogin(ActionEvent e) {
        String username = loginUsernameField.getText().trim();
        String password = new String(loginPasswordField.getPassword());

        UserAuthService.LoginResult result = authService.attemptLogin(username, password);

        switch (result.status) {
            case SUCCESS:
                loginErrorLabel.setText(" ");
                mainFrame.onLoginSuccess(result.user);
                break;
            case LOCKED_OUT:
                loginErrorLabel.setText("Too many failed attempts. Try again in a moment.");
                break;
            case INVALID_CREDENTIALS:
            default:
                loginErrorLabel.setText("Incorrect username or password.");
                break;
        }
    }

    // ------------------------------------------------------------
    // REGISTER FORM
    // ------------------------------------------------------------
    private JPanel buildRegisterForm() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        regNameField = new JTextField();
        regAgeField = new JTextField();
        regIncomeField = new JTextField();
        regUsernameField = new JTextField();
        regPasswordField = new JPasswordField();
        registerErrorLabel = new JLabel(" ");
        registerErrorLabel.setFont(UITheme.FONT_SMALL);
        registerErrorLabel.setForeground(UITheme.ERROR_RED);

        JRadioButton allowanceOption = new JRadioButton("Receive Allowance");
        JRadioButton earningOption = new JRadioButton("Earn");
        JRadioButton startingOption = new JRadioButton("Just Starting");
        allowanceOption.setOpaque(false);
        earningOption.setOpaque(false);
        startingOption.setOpaque(false);
        allowanceOption.setSelected(true);

        earningStatusGroup = new ButtonGroup();
        earningStatusGroup.add(allowanceOption);
        earningStatusGroup.add(earningOption);
        earningStatusGroup.add(startingOption);

        // Vertical list instead of a 3-column grid - a 3-way split
        // squeezed "Receive Allowance" too narrow to read. A single
        // column also matches the original design spec's mockup.
        JPanel statusRow = new JPanel();
        statusRow.setLayout(new BoxLayout(statusRow, BoxLayout.Y_AXIS));
        statusRow.setOpaque(false);
        allowanceOption.setAlignmentX(Component.LEFT_ALIGNMENT);
        earningOption.setAlignmentX(Component.LEFT_ALIGNMENT);
        startingOption.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusRow.add(allowanceOption);
        statusRow.add(earningOption);
        statusRow.add(startingOption);

        panel.add(formLabel("Name"));
        panel.add(styledField(regNameField));
        panel.add(Box.createVerticalStrut(8));
        panel.add(formLabel("Age"));
        panel.add(styledField(regAgeField));
        panel.add(Box.createVerticalStrut(8));
        panel.add(formLabel("I currently:"));
        panel.add(statusRow);
        panel.add(Box.createVerticalStrut(8));
        panel.add(formLabel("Income / Allowance"));
        panel.add(styledField(regIncomeField));
        panel.add(Box.createVerticalStrut(8));
        panel.add(formLabel("Username"));
        panel.add(styledField(regUsernameField));
        panel.add(Box.createVerticalStrut(8));
        panel.add(formLabel("Password"));
        panel.add(styledField(regPasswordField));
        panel.add(Box.createVerticalStrut(8));
        panel.add(registerErrorLabel);
        panel.add(Box.createVerticalStrut(8));

        JButton createAccountButton = new RoundedButton("CREATE ACCOUNT", UITheme.SUCCESS_GREEN);
        createAccountButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createAccountButton.addActionListener(this::handleRegister);
        panel.add(createAccountButton);

        return panel;
    }

    /**
     * Handles the Create Account click.
     * TIER 1 validation happens here (blank fields, non-numeric
     * age/income, negative income) before anything is sent to
     * UserAuthService - see Section 7 of the project report for
     * the full tiered-validation explanation.
     */
    private void handleRegister(ActionEvent e) {
        String name = regNameField.getText().trim();
        String ageText = regAgeField.getText().trim();
        String incomeText = regIncomeField.getText().trim();
        String username = regUsernameField.getText().trim();
        String password = new String(regPasswordField.getPassword());

        if (name.isEmpty() || ageText.isEmpty() || incomeText.isEmpty()
                || username.isEmpty() || password.isEmpty()) {
            registerErrorLabel.setText("Please fill in all fields.");
            return;
        }

        int age;
        double income;
        try {
            age = Integer.parseInt(ageText);
            income = Double.parseDouble(incomeText);
        } catch (NumberFormatException ex) {
            registerErrorLabel.setText("Age and Income must be numbers.");
            return;
        }

        if (age <= 0 || age > 120) {
            registerErrorLabel.setText("Please enter a valid age.");
            return;
        }
        if (income < 0) {
            registerErrorLabel.setText("Income/Allowance cannot be negative.");
            return;
        }

        String earningStatus = getSelectedEarningStatus();

        UserAuthService.RegisterResult result =
                authService.register(name, age, earningStatus, income, username, password);

        if (result.success) {
            registerErrorLabel.setText(" ");
            mainFrame.onLoginSuccess(result.user);
        } else {
            registerErrorLabel.setText(result.message);
        }
    }

    private String getSelectedEarningStatus() {
        java.util.Enumeration<javax.swing.AbstractButton> buttons = earningStatusGroup.getElements();
        while (buttons.hasMoreElements()) {
            javax.swing.AbstractButton button = buttons.nextElement();
            if (button.isSelected()) {
                if (button.getText().equals("Earn")) return "EARNING";
                if (button.getText().equals("Just Starting")) return "STARTING";
                return "ALLOWANCE";
            }
        }
        return "ALLOWANCE";
    }

    // ------------------------------------------------------------
    // Small shared helpers for consistent field styling
    // ------------------------------------------------------------
    private JLabel formLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SMALL);
        label.setForeground(UITheme.TEXT_SECONDARY);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JComponent styledField(JTextField field) {
        field.setFont(UITheme.FONT_BODY);
        // Explicit preferred width so the card has a comfortable,
        // consistent size instead of shrinking to the smallest
        // field's natural (tiny) default width.
        field.setPreferredSize(new Dimension(320, 34));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return field;
    }
}
