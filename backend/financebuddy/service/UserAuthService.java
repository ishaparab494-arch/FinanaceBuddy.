package financebuddy.service;

import financebuddy.dao.UserDAO;
import financebuddy.model.User;

/*
 * ===========================================================
 *  IN SIMPLE WORDS (for viva)
 * ===========================================================
 *  Login and registration RULES live here. Main rule: after 3 wrong
 *  passwords in a row, login is locked for 15 seconds. It counts the
 *  failed attempts and asks UserDAO to check the database.
 *  Validation happens in 3 layers: the screen (blank fields), this service
 *  (attempt limit), and the database (UNIQUE username).
 * ===========================================================
 */
/**
 * UserAuthService
 * -------------------------------------------------------------
 * Handles login + registration business rules - specifically the
 * "lock out after 3 wrong attempts" rule described in Section 7
 * of the project report. The LandingPanel UI only asks this class
 * "can this user log in?" - it never decides the lockout rule
 * itself (that would be mixing UI and logic, which we're avoiding
 * throughout this project).
 * -------------------------------------------------------------
 */
public class UserAuthService {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final long LOCKOUT_DURATION_MS = 15_000; // 15 second cooldown

    private final UserDAO userDAO;

    private int failedAttempts = 0;
    private long lockedUntilMillis = 0;

    public UserAuthService() {
        this.userDAO = new UserDAO();
    }

    public enum LoginStatus { SUCCESS, INVALID_CREDENTIALS, LOCKED_OUT }

    public static class LoginResult {
        public final LoginStatus status;
        public final User user; // null unless status == SUCCESS

        public LoginResult(LoginStatus status, User user) {
            this.status = status;
            this.user = user;
        }
    }

    public static class RegisterResult {
        public final boolean success;
        public final User user;    // null if registration failed
        public final String message; // error message if it failed

        public RegisterResult(boolean success, User user, String message) {
            this.success = success;
            this.user = user;
            this.message = message;
        }
    }

    /**
     * Attempts a login. Implements the 3-tier flow described in
     * the report:
     *   Tier 1 (UI): the button itself; nothing to do here.
     *   Tier 2 (this method): tracks failed attempts and enforces
     *     the temporary lockout after 3 wrong tries in a row.
     *   Tier 3 (database, via UserDAO.login): the actual
     *     credential check against stored data.
     */
    public LoginResult attemptLogin(String username, String password) {
        if (System.currentTimeMillis() < lockedUntilMillis) {
            return new LoginResult(LoginStatus.LOCKED_OUT, null);
        }

        User user = userDAO.login(username, password);

        if (user != null) {
            failedAttempts = 0; // reset on success
            return new LoginResult(LoginStatus.SUCCESS, user);
        }

        // Wrong password: count it. On the 3rd wrong try, remember the time
        // until which login is blocked (now + 15 seconds).
        failedAttempts++;
        if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
            lockedUntilMillis = System.currentTimeMillis() + LOCKOUT_DURATION_MS;
            failedAttempts = 0; // reset the counter now that lockout has engaged
            return new LoginResult(LoginStatus.LOCKED_OUT, null);
        }

        return new LoginResult(LoginStatus.INVALID_CREDENTIALS, null);
    }

    /**
     * Registers a new user. UserDAO.registerUser() returns -1 if
     * the insert failed (e.g. the database's UNIQUE constraint on
     * username rejected a duplicate) - this is Tier 3 protection
     * even if a Tier 1 UI check were somehow bypassed.
     */
    public RegisterResult register(String name, int age, String earningStatus,
                                    double income, String username, String password) {
        User newUser = new User(name, age, earningStatus, income, username, password);
        int generatedId = userDAO.registerUser(newUser);

        if (generatedId == -1) {
            return new RegisterResult(false, null,
                    "That username is already taken, or something went wrong. Please try again.");
        }

        newUser.setUserId(generatedId);
        return new RegisterResult(true, newUser, null);
    }
}
