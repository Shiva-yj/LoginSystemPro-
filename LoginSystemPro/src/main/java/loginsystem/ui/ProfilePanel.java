package loginsystem.ui;

import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import loginsystem.model.User;
import loginsystem.service.AuthService;

/** Edit profile details and change password. */
public class ProfilePanel extends JPanel {
    public ProfilePanel(User user, AuthService auth, Runnable onProfileChanged) {
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setLayout(new GridLayout(1, 2, 20, 0));

        // ---- profile card
        JTextField name = Theme.style(new JTextField(user.getFullName(), 20));
        JTextField email = Theme.style(new JTextField(user.getEmail(), 20));
        JTextField uname = Theme.style(new JTextField(user.getUsername(), 20));
        uname.setEditable(false);
        uname.setBackground(new Color(241, 245, 249));
        JButton save = Theme.button("Save Changes", Theme.Kind.PRIMARY);
        save.addActionListener(e -> {
            try {
                auth.updateProfile(user, name.getText(), email.getText());
                onProfileChanged.run();
                JOptionPane.showMessageDialog(this, "Profile updated.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot save", JOptionPane.WARNING_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Storage error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel profile = Theme.card();
        profile.setLayout(new BoxLayout(profile, BoxLayout.Y_AXIS));
        JLabel h1 = Theme.label("Profile", Theme.HEADING, Theme.TEXT);
        h1.setAlignmentX(LEFT_ALIGNMENT);
        profile.add(h1);
        profile.add(Theme.gap(14));
        profile.add(Theme.labeled("USERNAME (cannot be changed)", uname));
        profile.add(Theme.gap(10));
        profile.add(Theme.labeled("FULL NAME", name));
        profile.add(Theme.gap(10));
        profile.add(Theme.labeled("EMAIL", email));
        profile.add(Theme.gap(16));
        save.setAlignmentX(LEFT_ALIGNMENT);
        profile.add(save);
        profile.add(Box.createVerticalGlue());

        // ---- password card
        JPasswordField oldPw = Theme.style(new JPasswordField(20));
        JPasswordField newPw = Theme.style(new JPasswordField(20));
        JPasswordField confirm = Theme.style(new JPasswordField(20));
        Theme.StrengthBar bar = new Theme.StrengthBar();
        bar.attach(newPw);
        JButton change = Theme.button("Update Password", Theme.Kind.PRIMARY);
        change.addActionListener(e -> {
            try {
                auth.changePassword(user, oldPw.getPassword(), newPw.getPassword(), confirm.getPassword());
                oldPw.setText(""); newPw.setText(""); confirm.setText("");
                JOptionPane.showMessageDialog(this, "Password changed.", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot change", JOptionPane.WARNING_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Storage error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel pw = Theme.card();
        pw.setLayout(new BoxLayout(pw, BoxLayout.Y_AXIS));
        JLabel h2 = Theme.label("Change password", Theme.HEADING, Theme.TEXT);
        h2.setAlignmentX(LEFT_ALIGNMENT);
        pw.add(h2);
        pw.add(Theme.gap(14));
        pw.add(Theme.labeled("CURRENT PASSWORD", oldPw));
        pw.add(Theme.gap(10));
        pw.add(Theme.labeled("NEW PASSWORD", newPw));
        pw.add(Theme.gap(6));
        pw.add(bar);
        pw.add(Theme.gap(6));
        pw.add(Theme.labeled("CONFIRM NEW PASSWORD", confirm));
        pw.add(Theme.gap(16));
        change.setAlignmentX(LEFT_ALIGNMENT);
        pw.add(change);
        pw.add(Box.createVerticalGlue());

        add(profile);
        add(pw);
    }
}
