package loginsystem.ui;

import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import loginsystem.service.AuthService;

/** Two-step recovery: find account -> answer security question and set a new password. */
public class ForgotPasswordDialog extends JDialog {
    private final JTextField userField = Theme.style(new JTextField(24));
    private final JLabel question = Theme.label(" ", Theme.BOLD, Theme.TEXT);
    private final JTextField answerField = Theme.style(new JTextField(24));
    private final JPasswordField newPass = Theme.style(new JPasswordField(24));
    private final JPasswordField confirm = Theme.style(new JPasswordField(24));
    private final Theme.StrengthBar strength = new Theme.StrengthBar();
    private final JPanel step2 = new JPanel();
    private final JButton action = Theme.button("Find account", Theme.Kind.PRIMARY);
    private boolean found;

    public ForgotPasswordDialog(JFrame owner, AuthService auth) {
        super(owner, "Reset password", true);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 12, 32));

        JLabel title = Theme.label("Reset your password", Theme.HEADING, Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        form.add(title);
        form.add(Theme.gap(14));
        form.add(Theme.labeled("USERNAME", userField));
        form.add(Theme.gap(12));

        step2.setLayout(new BoxLayout(step2, BoxLayout.Y_AXIS));
        step2.setOpaque(false);
        step2.setAlignmentX(LEFT_ALIGNMENT);
        JLabel q = Theme.label("SECURITY QUESTION", Theme.SMALL, Theme.MUTED);
        q.setAlignmentX(LEFT_ALIGNMENT);
        question.setAlignmentX(LEFT_ALIGNMENT);
        step2.add(q);
        step2.add(Theme.gap(4));
        step2.add(question);
        step2.add(Theme.gap(10));
        step2.add(Theme.labeled("YOUR ANSWER", answerField));
        step2.add(Theme.gap(10));
        step2.add(Theme.labeled("NEW PASSWORD", newPass));
        step2.add(Theme.gap(6));
        strength.attach(newPass);
        step2.add(strength);
        step2.add(Theme.gap(6));
        step2.add(Theme.labeled("CONFIRM NEW PASSWORD", confirm));
        step2.setVisible(false);
        form.add(step2);

        JButton cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
        cancel.addActionListener(e -> dispose());
        action.addActionListener(e -> {
            try {
                if (!found) {
                    String qu = auth.getSecurityQuestion(userField.getText());
                    if (qu == null) {
                        JOptionPane.showMessageDialog(this, "No recoverable account found with that username.",
                                "Not found", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    found = true;
                    userField.setEditable(false);
                    question.setText("<html>" + qu + "</html>");
                    step2.setVisible(true);
                    action.setText("Reset Password");
                    pack();
                } else {
                    auth.resetPassword(userField.getText(), answerField.getText(),
                            newPass.getPassword(), confirm.getPassword());
                    JOptionPane.showMessageDialog(this, "Password updated. You can now sign in.",
                            "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot reset", JOptionPane.WARNING_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Storage error: " + ex.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        getRootPane().setDefaultButton(action);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));
        buttons.add(cancel);
        buttons.add(action);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }
}
