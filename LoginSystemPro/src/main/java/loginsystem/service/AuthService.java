package loginsystem.service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;
import loginsystem.model.Role;
import loginsystem.model.User;

/** Business logic: registration, login with lockout, recovery, profile and admin operations. */
public class AuthService {
    public static final int MAX_ATTEMPTS = 5;
    public static final long LOCK_MS = 2 * 60 * 1000L;

    public static final String[] SECURITY_QUESTIONS = {
        "What was the name of your first pet?",
        "What is your mother's maiden name?",
        "What city were you born in?",
        "What was the name of your first school?",
        "What is your favourite teacher's name?"
    };

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,20}");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public enum Status { SUCCESS, BAD_CREDENTIALS, LOCKED }

    public static final class LoginResult {
        public final Status status;
        public final User user;
        public final long previousLogin;
        public final int attemptsLeft;      // -1 when unknown
        public final long lockSecondsLeft;

        LoginResult(Status s, User u, long prev, int attemptsLeft, long lockSecs) {
            this.status = s; this.user = u; this.previousLogin = prev;
            this.attemptsLeft = attemptsLeft; this.lockSecondsLeft = lockSecs;
        }
    }

    private final UserRepository repo;
    private final ActivityLog log;

    public AuthService(UserRepository repo, ActivityLog log) {
        this.repo = repo;
        this.log = log;
    }

    // ---------------------------------------------------------------- validation

    private static void checkPassword(char[] pw, char[] confirm) {
        if (pw.length < 8)
            throw new IllegalArgumentException("Password must be at least 8 characters.");
        boolean letter = false, digit = false;
        for (char c : pw) {
            if (Character.isLetter(c)) letter = true;
            if (Character.isDigit(c)) digit = true;
        }
        if (!letter || !digit)
            throw new IllegalArgumentException("Password must contain at least one letter and one digit.");
        if (!Arrays.equals(pw, confirm))
            throw new IllegalArgumentException("Passwords do not match.");
    }

    private static void checkName(String name) {
        if (name.isEmpty()) throw new IllegalArgumentException("Full name is required.");
        if (name.length() > 60 || name.matches(".*[\\t\\r\\n].*"))
            throw new IllegalArgumentException("Full name is invalid.");
    }

    private void checkEmail(String email, String self) {
        if (!EMAIL.matcher(email).matches())
            throw new IllegalArgumentException("Please enter a valid email address.");
        if (repo.emailTaken(email, self))
            throw new IllegalArgumentException("That email is already registered.");
    }

    private static String normalize(String answer) { return answer.trim().toLowerCase(); }

    // ---------------------------------------------------------------- register / login

    public synchronized User register(String username, String fullName, String email, char[] password,
                                      char[] confirm, String question, String answer) throws IOException {
        username = username.trim();
        fullName = fullName.trim();
        email = email.trim();
        checkName(fullName);
        if (!USERNAME.matcher(username).matches())
            throw new IllegalArgumentException("Username must be 3-20 letters, digits or underscores.");
        if (repo.exists(username))
            throw new IllegalArgumentException("That username is already taken.");
        checkEmail(email, "");
        checkPassword(password, confirm);
        if (question == null || !Arrays.asList(SECURITY_QUESTIONS).contains(question))
            throw new IllegalArgumentException("Please choose a security question.");
        if (normalize(answer).length() < 2)
            throw new IllegalArgumentException("Security answer is too short.");

        Role role = repo.count() == 0 ? Role.ADMIN : Role.USER; // first account is the administrator
        String salt = PasswordUtil.newSalt();
        User u = new User(username, fullName, email, salt, PasswordUtil.hash(password, salt), role);
        u.setCreatedAt(System.currentTimeMillis());
        String aSalt = PasswordUtil.newSalt();
        u.setSecurity(question, aSalt, PasswordUtil.hash(normalize(answer).toCharArray(), aSalt));
        repo.save(u);
        log.log(username, "REGISTER", "role=" + role);
        return u;
    }

    public synchronized LoginResult login(String username, char[] password) throws IOException {
        User u = repo.find(username.trim());
        if (u == null) {
            PasswordUtil.hash(password, PasswordUtil.newSalt()); // equalise timing
            log.log(username.trim(), "LOGIN_FAILED", "unknown user");
            return new LoginResult(Status.BAD_CREDENTIALS, null, 0, -1, 0);
        }
        long now = System.currentTimeMillis();
        if (u.isLocked()) {
            log.log(u.getUsername(), "LOGIN_BLOCKED", "account locked");
            return new LoginResult(Status.LOCKED, null, 0, 0, (u.getLockedUntil() - now + 999) / 1000);
        }
        if (PasswordUtil.matches(password, u.getSalt(), u.getPasswordHash())) {
            long previous = u.getLastLogin();
            u.setFailedAttempts(0);
            u.setLockedUntil(0);
            u.setLastLogin(now);
            repo.save(u);
            log.log(u.getUsername(), "LOGIN", "success");
            return new LoginResult(Status.SUCCESS, u, previous, 0, 0);
        }
        return failure(u);
    }

    private LoginResult failure(User u) throws IOException {
        u.setFailedAttempts(u.getFailedAttempts() + 1);
        if (u.getFailedAttempts() >= MAX_ATTEMPTS) {
            u.setFailedAttempts(0);
            u.setLockedUntil(System.currentTimeMillis() + LOCK_MS);
            repo.save(u);
            log.log(u.getUsername(), "ACCOUNT_LOCKED", "too many failed attempts");
            return new LoginResult(Status.LOCKED, null, 0, 0, LOCK_MS / 1000);
        }
        repo.save(u);
        log.log(u.getUsername(), "LOGIN_FAILED", "wrong password");
        return new LoginResult(Status.BAD_CREDENTIALS, null, 0, MAX_ATTEMPTS - u.getFailedAttempts(), 0);
    }

    public void logout(User u, String reason) { log.log(u.getUsername(), "LOGOUT", reason); }

    // ---------------------------------------------------------------- account recovery

    /** @return the user's security question, or null if the user / question doesn't exist. */
    public String getSecurityQuestion(String username) {
        User u = repo.find(username.trim());
        return (u != null && u.hasSecurityQuestion()) ? u.getSecurityQuestion() : null;
    }

    public synchronized void resetPassword(String username, String answer, char[] newPw, char[] confirm)
            throws IOException {
        User u = repo.find(username.trim());
        if (u == null || !u.hasSecurityQuestion())
            throw new IllegalArgumentException("Password recovery is not available for this account.");
        if (u.isLocked())
            throw new IllegalArgumentException("Account is temporarily locked. Try again later.");
        if (!PasswordUtil.matches(normalize(answer).toCharArray(), u.getAnswerSalt(), u.getAnswerHash())) {
            failure(u);
            throw new IllegalArgumentException("Incorrect security answer.");
        }
        checkPassword(newPw, confirm);
        String salt = PasswordUtil.newSalt();
        u.setPassword(salt, PasswordUtil.hash(newPw, salt));
        u.setFailedAttempts(0);
        u.setLockedUntil(0);
        repo.save(u);
        log.log(u.getUsername(), "PASSWORD_RESET", "via security question");
    }

    // ---------------------------------------------------------------- profile

    public synchronized void updateProfile(User u, String fullName, String email) throws IOException {
        fullName = fullName.trim();
        email = email.trim();
        checkName(fullName);
        checkEmail(email, u.getUsername());
        u.setFullName(fullName);
        u.setEmail(email);
        repo.save(u);
        log.log(u.getUsername(), "PROFILE_UPDATED", "");
    }

    public synchronized void changePassword(User u, char[] oldPw, char[] newPw, char[] confirm)
            throws IOException {
        if (!PasswordUtil.matches(oldPw, u.getSalt(), u.getPasswordHash()))
            throw new IllegalArgumentException("Current password is incorrect.");
        checkPassword(newPw, confirm);
        if (Arrays.equals(oldPw, newPw))
            throw new IllegalArgumentException("New password must differ from the current one.");
        String salt = PasswordUtil.newSalt();
        u.setPassword(salt, PasswordUtil.hash(newPw, salt));
        repo.save(u);
        log.log(u.getUsername(), "PASSWORD_CHANGED", "");
    }

    // ---------------------------------------------------------------- admin

    private static void requireAdmin(User actor) {
        if (actor == null || !actor.isAdmin()) throw new SecurityException("Administrator rights required.");
    }

    public List<User> listUsers(User actor) {
        requireAdmin(actor);
        return repo.all();
    }

    public synchronized void deleteUser(User actor, String target) throws IOException {
        requireAdmin(actor);
        if (actor.getUsername().equalsIgnoreCase(target))
            throw new IllegalArgumentException("You cannot delete your own account.");
        if (!repo.exists(target)) throw new IllegalArgumentException("User not found.");
        repo.delete(target);
        log.log(actor.getUsername(), "USER_DELETED", target);
    }

    public synchronized void setRole(User actor, String target, Role role) throws IOException {
        requireAdmin(actor);
        if (actor.getUsername().equalsIgnoreCase(target))
            throw new IllegalArgumentException("You cannot change your own role.");
        User u = repo.find(target);
        if (u == null) throw new IllegalArgumentException("User not found.");
        u.setRole(role);
        repo.save(u);
        log.log(actor.getUsername(), "ROLE_CHANGED", target + " -> " + role);
    }

    public synchronized void unlockUser(User actor, String target) throws IOException {
        requireAdmin(actor);
        User u = repo.find(target);
        if (u == null) throw new IllegalArgumentException("User not found.");
        u.setLockedUntil(0);
        u.setFailedAttempts(0);
        repo.save(u);
        log.log(actor.getUsername(), "USER_UNLOCKED", target);
    }

    /** Admins see everything, normal users only their own events. */
    public List<ActivityLog.Entry> activityFor(User actor) {
        return log.read(actor.isAdmin() ? null : actor.getUsername());
    }
}
