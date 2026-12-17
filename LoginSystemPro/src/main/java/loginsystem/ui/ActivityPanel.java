package loginsystem.ui;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import loginsystem.model.User;
import loginsystem.service.ActivityLog;
import loginsystem.service.AuthService;

public class ActivityPanel extends JPanel {
    private final User actor;
    private final AuthService auth;
    private final DefaultTableModel model = Theme.readOnlyModel("Time", "User", "Event", "Details");

    public ActivityPanel(User actor, AuthService auth) {
        this.actor = actor;
        this.auth = auth;
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        setLayout(new BorderLayout(0, 14));

        JTable table = Theme.table(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(226, 232, 240)));
        JButton refresh = Theme.button("Refresh", Theme.Kind.SECONDARY);
        refresh.addActionListener(e -> refresh());

        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(Theme.label(actor.isAdmin() ? "Activity log (all users)" : "My recent activity",
                Theme.HEADING, Theme.TEXT), BorderLayout.WEST);
        head.add(refresh, BorderLayout.EAST);
        add(head, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        refresh();
    }

    public final void refresh() {
        model.setRowCount(0);
        for (ActivityLog.Entry e : auth.activityFor(actor))
            model.addRow(new Object[]{Theme.fmt(e.time), e.user, e.event, e.detail});
    }
}
