package loginsystem.ui;

import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import loginsystem.service.AuthService;

public class RegisterDialog extends JDialog {
    private final JTextField nameField = Theme.style(new JTextField(24));
    private final JTextField emailField = Theme.style(new JTextField(24));
    private final JTextField userField = Theme.style(new JTextField(24));
    private final JPasswordField passField = Theme.style(new JPasswordField(24));
    private final JPasswordField confirmField = Theme.style(new JPasswordField(24));
    private final JComboBox<String> questionBox = Theme.style(new JComboBox<>(AuthService.SECURITY_QUESTIONS));
    private final JTextField answerField = Theme.style(new JTextField(24));
    private final Theme.StrengthBar strength = new Theme.StrengthBar();
    private String registered;

    public RegisterDialog(JFrame owner, AuthService auth) {
        super(owner, "Create account", true);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));

        JLabel title = Theme.label("Create your account", Theme.HEADING, Theme.TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        form.add(title);
        form.add(Theme.gap(14));
        form.add(Theme.labeled("FULL NAME", nameField));
        form.add(Theme.gap(10));
        form.add(Theme.labeled("EMAIL", emailField));
        form.add(Theme.gap(10));
        form.add(Theme.labeled("USERNAME", userField));
        form.add(Theme.gap(10));
        form.add(Theme.labeled("PASSWORD  (min 8 chars, letters + digits)", passField));
        form.add(Theme.gap(6));
        strength.attach(passField);
        form.add(strength);
        form.add(Theme.gap(6));
        form.add(Theme.labeled("CONFIRM PASSWORD", confirmField));
        form.add(Theme.gap(10));
        form.add(Theme.labeled("SECURITY QUESTION (for password recovery)", questionBox));
        form.add(Theme.gap(10));
        form.add(Theme.labeled("YOUR ANSWER", answerField));

        JButton ok = Theme.button("Create Account", Theme.Kind.PRIMARY);
        JButton cancel = Theme.button("Cancel", Theme.Kind.SECONDARY);
        ok.addActionListener(e -> {
            try {
                auth.register(userField.getText(), nameField.getText(), emailField.getText(),
                        passField.getPassword(), confirmField.getPassword(),
                        (String) questionBox.getSelectedItem(), answerField.getText());
                registered = userField.getText().trim();
                dispose();
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Cannot register", JOptionPane.WARNING_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Could not save user: " + ex.getMessage(),
                        "Storage error", JOptionPane.ERROR_MESSAGE);
            }
        });
        cancel.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(ok);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.setBackground(Color.WHITE);
        buttons.setBorder(BorderFactory.createEmptyBorder(0, 24, 12, 24));
        buttons.add(cancel);
        buttons.add(ok);

        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Username that was registered, or null if the dialog was cancelled. */
    public String getRegisteredUsername() { return registered; }
}
