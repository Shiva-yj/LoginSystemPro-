package loginsystem.ui;

import java.awt.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.prefs.Preferences;
import javax.swing.*;
import loginsystem.service.AuthService;

public class LoginFrame extends JFrame {
    private static final Preferences PREFS = Preferences.userNodeForPackage(LoginFrame.class);

    private final AuthService auth;
    private final JTextField userField = Theme.style(new JTextField(22));
    private final JPasswordField passField = Theme.style(new JPasswordField(22));
    private final JCheckBox remember = new JCheckBox("Remember username");
    private final JLabel status = Theme.label(" ", Theme.BASE, Theme.DANGER);
    private final JButton loginBtn = Theme.button("Sign In", Theme.Kind.PRIMARY);
    private javax.swing.Timer lockTimer;

    public LoginFrame(AuthService auth) {
        super("Secure App - Sign In");
        this.auth = auth;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // ---- left branding panel
        Theme.GradientPanel left = new Theme.GradientPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBorder(BorderFactory.createEmptyBorder(0, 32, 0, 32));
        left.setPreferredSize(new Dimension(300, 500));
        left.add(Box.createVerticalGlue());
        left.add(Theme.label("Secure App", Theme.TITLE, Color.WHITE));
        left.add(Theme.gap(10));
        left.add(Theme.label("<html>Hashed passwords,<br>lockout protection and<br>full activity tracking.</html>",
                Theme.BASE, new Color(224, 231, 255)));
        left.add(Box.createVerticalGlue());

        // ---- right form panel
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(36, 40, 28, 40));

        JLabel title = Theme.label("Welcome back", Theme.TITLE, Theme.TEXT);
        JLabel sub = Theme.label("Sign in to continue to your dashboard", Theme.BASE, Theme.MUTED);
        title.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        form.add(title);
        form.add(Theme.gap(4));
        form.add(sub);
        form.add(Theme.gap(22));
        form.add(Theme.labeled("USERNAME", userField));
        form.add(Theme.gap(12));
        form.add(Theme.labeled("PASSWORD", passField));
        form.add(Theme.gap(8));

        JCheckBox show = new JCheckBox("Show password");
        char echo = passField.getEchoChar();
        show.addActionListener(e -> passField.setEchoChar(show.isSelected() ? (char) 0 : echo));
        for (JCheckBox c : new JCheckBox[]{remember, show}) { c.setOpaque(false); c.setForeground(Theme.MUTED); }
        JButton forgot = Theme.link("Forgot password?");
        forgot.addActionListener(e -> new ForgotPasswordDialog(this, auth).setVisible(true));

        JPanel opts = new JPanel(new BorderLayout());
        opts.setOpaque(false);
        JPanel checks = new JPanel(new GridLayout(2, 1));
        checks.setOpaque(false);
        checks.add(remember);
        checks.add(show);
        opts.add(checks, BorderLayout.WEST);
        opts.add(forgot, BorderLayout.EAST);
        opts.setAlignmentX(LEFT_ALIGNMENT);
        opts.setMaximumSize(new Dimension(Integer.MAX_VALUE, opts.getPreferredSize().height));
        form.add(opts);

        form.add(Theme.gap(10));
        status.setAlignmentX(LEFT_ALIGNMENT);
        form.add(status);
        form.add(Theme.gap(8));
        form.add(Theme.fullWidth(loginBtn));
        form.add(Theme.gap(14));

        JPanel reg = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        reg.setOpaque(false);
        JButton createBtn = Theme.link("Create account");
        createBtn.addActionListener(e -> {
            RegisterDialog d = new RegisterDialog(this, auth);
            d.setVisible(true);
            if (d.getRegisteredUsername() != null) {
                userField.setText(d.getRegisteredUsername());
                passField.requestFocusInWindow();
                status.setForeground(Theme.SUCCESS);
                status.setText("Account created. Please sign in.");
            }
        });
        reg.add(Theme.label("New here?", Theme.BASE, Theme.MUTED));
        reg.add(createBtn);
        reg.setAlignmentX(LEFT_ALIGNMENT);
        form.add(reg);

        loginBtn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);

        String saved = PREFS.get("username", "");
        if (!saved.isEmpty()) { userField.setText(saved); remember.setSelected(true); }

        setLayout(new BorderLayout());
        add(left, BorderLayout.WEST);
        add(form, BorderLayout.CENTER);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void error(String msg) {
        status.setForeground(Theme.DANGER);
        status.setText("<html>" + msg + "</html>");
    }

    private void doLogin() {
        String username = userField.getText().trim();
        char[] password = passField.getPassword();
        if (username.isEmpty() || password.length == 0) {
            error("Enter your username and password.");
            return;
        }
        try {
            AuthService.LoginResult r = auth.login(username, password);
            Arrays.fill(password, '\0');
            switch (r.status) {
                case SUCCESS:
                    if (remember.isSelected()) PREFS.put("username", username); else PREFS.remove("username");
                    new DashboardFrame(r.user, r.previousLogin, auth).setVisible(true);
                    dispose();
                    break;
                case LOCKED:
                    startLockCountdown(r.lockSecondsLeft);
                    break;
                default:
                    error(r.attemptsLeft >= 0
                            ? "Invalid username or password. " + r.attemptsLeft + " attempt(s) left."
                            : "Invalid username or password.");
                    passField.setText("");
                    passField.requestFocusInWindow();
            }
        } catch (IOException ex) {
            error("Storage error: " + ex.getMessage());
        }
    }

    /** Disables the form and counts down while the account is locked. */
    private void startLockCountdown(long seconds) {
        if (lockTimer != null) lockTimer.stop();
        passField.setText("");
        loginBtn.setEnabled(false);
        long[] left = {seconds};
        lockTimer = new javax.swing.Timer(1000, null);
        lockTimer.addActionListener(e -> {
            if (left[0] <= 0) {
                lockTimer.stop();
                loginBtn.setEnabled(true);
                status.setText(" ");
                return;
            }
            error("Account locked after too many failed attempts.<br>Try again in " + left[0] + "s.");
            left[0]--;
        });
        lockTimer.setInitialDelay(0);
        lockTimer.start();
    }
}
