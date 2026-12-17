package loginsystem.ui;

import java.awt.*;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import loginsystem.model.Role;
import loginsystem.model.User;
import loginsystem.service.AuthService;

/** Admin-only user management. */
public class UsersPanel extends JPanel {
    private final User actor;
    private final AuthService auth;
    private final DefaultTableModel model =
            Theme.readOnlyModel("Username", "Full name", "Email", "Role", "Created", "Status");
    private final JTable table = Theme.table(model);

    public UsersPanel(User actor, AuthService auth) {
        this.actor = actor;
        this.auth = auth;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setLayout(new BorderLayout(0, 14));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));

        JButton refresh = Theme.button("Refresh", Theme.Kind.SECONDARY);
        JButton role = Theme.button("Promote / Demote", Theme.Kind.SECONDARY);
        JButton unlock = Theme.button("Unlock", Theme.Kind.SECONDARY);
        JButton delete = Theme.button("Delete User", Theme.Kind.DANGER);
        refresh.addActionListener(e -> refresh());
        role.addActionListener(e -> run(u -> {
            Role target = "ADMIN".equals(valueAt(u, 3)) ? Role.USER : Role.ADMIN;
            auth.setRole(actor, u, target);
        }));
        unlock.addActionListener(e -> run(u -> auth.unlockUser(actor, u)));
        delete.addActionListener(e -> {
            String u = selected();
            if (u == null) return;
            if (JOptionPane.showConfirmDialog(this, "Delete user '" + u + "'? This cannot be undone.",
                    "Confirm delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                run(x -> auth.deleteUser(actor, x));
            }
        });

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);
        bar.add(refresh); bar.add(role); bar.add(unlock); bar.add(delete);

        add(Theme.label("User management", Theme.HEADING, Theme.TEXT), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(bar, BorderLayout.NORTH);
        center.add(sp, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    private interface Action { void apply(String username) throws IOException; }

    private String selected() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a user first.", "No selection", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (String) table.getValueAt(r, 0);
    }

    private String valueAt(String username, int col) {
        for (int i = 0; i < model.getRowCount(); i++)
            if (username.equals(model.getValueAt(i, 0))) return String.valueOf(model.getValueAt(i, col));
        return "";
    }

    private void run(Action a) {
        String u = selected();
        if (u == null) return;
        try {
            a.apply(u);
        } catch (IllegalArgumentException | SecurityException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Not allowed", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Storage error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        refresh();
    }

    public final void refresh() {
        model.setRowCount(0);
        for (User u : auth.listUsers(actor)) {
            model.addRow(new Object[]{u.getUsername(), u.getFullName(), u.getEmail(), u.getRole().name(),
                    Theme.fmt(u.getCreatedAt()), u.isLocked() ? "Locked" : "Active"});
        }
    }
}
