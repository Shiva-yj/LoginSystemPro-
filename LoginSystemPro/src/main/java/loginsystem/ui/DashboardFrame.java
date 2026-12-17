package loginsystem.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import loginsystem.model.User;
import loginsystem.service.AuthService;

/** Main screen after login: tabs, session countdown and idle auto-logout. */
public class DashboardFrame extends JFrame {
    static final int TIMEOUT_SECONDS = 5 * 60;

    private final User user;
    private final AuthService auth;
    private final JLabel chip = Theme.label("", Theme.BOLD, Color.WHITE);
    private final JLabel session = Theme.label("", Theme.BASE, new Color(224, 231, 255));
    private final HomePanel home;
    private final ActivityPanel activity;
    private final UsersPanel users;
    private final javax.swing.Timer clock;
    private final AWTEventListener idleListener;
    private long lastActivity = System.currentTimeMillis();

    public DashboardFrame(User user, long previousLogin, AuthService auth) {
        super("Secure App - Dashboard");
        this.user = user;
        this.auth = auth;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        // ---- header
        JPanel header = new Theme.GradientPanel();
        header.setLayout(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 24));
        header.add(Theme.label("Secure App", Theme.HEADING, Color.WHITE), BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setOpaque(false);
        JButton logout = Theme.button("Logout", Theme.Kind.LIGHT);
        logout.addActionListener(e -> logout("user logout"));
        right.add(session);
        right.add(chip);
        right.add(logout);
        header.add(right, BorderLayout.EAST);

        // ---- tabs
        home = new HomePanel(user, previousLogin, auth);
        activity = new ActivityPanel(user, auth);
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BOLD);
        tabs.addTab("Home", home);
        tabs.addTab("Profile", new ProfilePanel(user, auth, this::profileChanged));
        if (user.isAdmin()) {
            users = new UsersPanel(user, auth);
            tabs.addTab("Users", users);
        } else {
            users = null;
        }
        tabs.addTab("Activity", activity);
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c == activity) activity.refresh();
            if (c == users) users.refresh();
            if (c == home) home.refresh();
        });

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        updateChip();

        // ---- idle auto-logout
        idleListener = ev -> lastActivity = System.currentTimeMillis();
        Toolkit.getDefaultToolkit().addAWTEventListener(idleListener,
                AWTEvent.MOUSE_EVENT_MASK | AWTEvent.MOUSE_MOTION_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
        clock = new javax.swing.Timer(1000, e -> tick());
        clock.setInitialDelay(0);
        clock.start();

        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { quit(); }
        });
        setSize(880, 560);
        setMinimumSize(new Dimension(760, 480));
        setLocationRelativeTo(null);
    }

    private void updateChip() { chip.setText(user.getFullName() + "  |  " + user.getRole()); }

    private void profileChanged() {
        updateChip();
        home.refresh();
    }

    private void tick() {
        long left = TIMEOUT_SECONDS - (System.currentTimeMillis() - lastActivity) / 1000;
        if (left <= 0) {
            logout("session timed out");
            JOptionPane.showMessageDialog(null, "You were signed out due to inactivity.",
                    "Session expired", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        session.setText(String.format("Auto-logout in %02d:%02d", left / 60, left % 60));
    }

    private void stopWatchers() {
        clock.stop();
        Toolkit.getDefaultToolkit().removeAWTEventListener(idleListener);
    }

    private void logout(String reason) {
        stopWatchers();
        auth.logout(user, reason);
        new LoginFrame(auth).setVisible(true);
        dispose();
    }

    private void quit() {
        stopWatchers();
        auth.logout(user, "window closed");
        dispose();
        System.exit(0);
    }
}
