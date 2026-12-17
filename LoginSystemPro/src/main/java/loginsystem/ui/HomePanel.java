package loginsystem.ui;

import java.awt.*;
import javax.swing.*;
import loginsystem.model.User;
import loginsystem.service.AuthService;

public class HomePanel extends JPanel {
    private final User user;
    private final long previousLogin;
    private final AuthService auth;

    public HomePanel(User user, long previousLogin, AuthService auth) {
        this.user = user;
        this.previousLogin = previousLogin;
        this.auth = auth;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        setLayout(new BorderLayout(0, 20));
        refresh();
    }

    public final void refresh() {
        removeAll();
        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        JLabel hello = Theme.label("Welcome, " + user.getFullName() + "!", Theme.TITLE, Theme.TEXT);
        JLabel sub = Theme.label("You are signed in as @" + user.getUsername() + " (" + user.getEmail() + ")",
                Theme.BASE, Theme.MUTED);
        hello.setAlignmentX(LEFT_ALIGNMENT);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        top.add(hello);
        top.add(Theme.gap(4));
        top.add(sub);

        JPanel grid = new JPanel(new GridLayout(0, 2, 16, 16));
        grid.setOpaque(false);
        grid.add(Theme.statCard("ACCOUNT ROLE", user.getRole().name()));
        grid.add(Theme.statCard("MEMBER SINCE", Theme.fmt(user.getCreatedAt())));
        grid.add(Theme.statCard("PREVIOUS LOGIN", previousLogin == 0 ? "First login" : Theme.fmt(previousLogin)));
        if (user.isAdmin()) {
            grid.add(Theme.statCard("REGISTERED USERS", String.valueOf(auth.listUsers(user).size())));
        } else {
            grid.add(Theme.statCard("SECURITY", user.hasSecurityQuestion() ? "Recovery enabled" : "No recovery set"));
        }

        add(top, BorderLayout.NORTH);
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(grid, BorderLayout.NORTH);
        add(wrap, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
