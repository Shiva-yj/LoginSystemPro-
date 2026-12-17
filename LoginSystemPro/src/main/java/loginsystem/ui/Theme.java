package loginsystem.ui;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

/** Shared colours, fonts and small styled-component factories. */
public final class Theme {
    public static final Color PRIMARY = new Color(79, 70, 229);
    public static final Color PRIMARY_DARK = new Color(55, 48, 163);
    public static final Color PRIMARY_LIGHT = new Color(238, 242, 255);
    public static final Color BG = new Color(244, 246, 251);
    public static final Color CARD = Color.WHITE;
    public static final Color TEXT = new Color(15, 23, 42);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color BORDER = new Color(203, 213, 225);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color ORANGE = new Color(249, 115, 22);
    public static final Color WARN = new Color(234, 179, 8);

    public static final Font BASE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = BASE.deriveFont(Font.BOLD);
    public static final Font SMALL = BASE.deriveFont(Font.BOLD, 12f);
    public static final Font TITLE = BASE.deriveFont(Font.BOLD, 26f);
    public static final Font HEADING = BASE.deriveFont(Font.BOLD, 18f);

    private static final SimpleDateFormat DATE = new SimpleDateFormat("dd MMM yyyy, HH:mm");

    private Theme() { }

    public static String fmt(long millis) {
        return millis <= 0 ? "-" : DATE.format(new Date(millis));
    }

    public static void install() {
        for (String k : new String[]{"Label", "Button", "TextField", "PasswordField", "ComboBox",
                "CheckBox", "Table", "TableHeader", "TabbedPane", "OptionPane.messageFont",
                "OptionPane.buttonFont"}) {
            UIManager.put(k + ".font", BASE);
        }
    }

    // ------------------------------------------------------------ components

    public enum Kind { PRIMARY, SECONDARY, DANGER, LIGHT }

    private static final class RoundButton extends JButton {
        private final Kind kind;
        private boolean hover;

        RoundButton(String text, Kind kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(BOLD);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
            setForeground(kind == Kind.SECONDARY ? TEXT : kind == Kind.LIGHT ? PRIMARY : Color.WHITE);
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill;
            switch (kind) {
                case PRIMARY:   fill = hover ? PRIMARY_DARK : PRIMARY; break;
                case DANGER:    fill = hover ? DANGER.darker() : DANGER; break;
                case LIGHT:     fill = hover ? PRIMARY_LIGHT : Color.WHITE; break;
                default:        fill = hover ? new Color(241, 245, 249) : Color.WHITE;
            }
            if (!isEnabled()) fill = new Color(226, 232, 240);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (kind == Kind.SECONDARY) {
                g2.setColor(BORDER);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton button(String text, Kind kind) { return new RoundButton(text, kind); }

    /** Text-only link style button. */
    public static JButton link(String text) {
        JButton b = new JButton(text);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setForeground(PRIMARY);
        b.setFont(BOLD);
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static <T extends JTextField> T style(T f) {
        f.setFont(BASE);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        return f;
    }

    public static JComboBox<String> style(JComboBox<String> c) {
        c.setFont(BASE);
        c.setBackground(Color.WHITE);
        return c;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** Small caption above a component, stacked vertically and stretched to full width. */
    public static JPanel labeled(String caption, JComponent c) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        JLabel l = label(caption, SMALL, MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        p.add(l);
        p.add(Box.createVerticalStrut(4));
        p.add(c);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    public static Component gap(int h) { return Box.createVerticalStrut(h); }

    public static JButton fullWidth(JButton b) {
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, b.getPreferredSize().height));
        return b;
    }

    public static JPanel card() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(new Color(226, 232, 240));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));
        return p;
    }

    public static JPanel statCard(String title, String value) {
        JPanel p = card();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(label(title, SMALL, MUTED));
        p.add(Box.createVerticalStrut(8));
        p.add(label(value, HEADING, TEXT));
        return p;
    }

    public static JTable table(DefaultTableModel model) {
        JTable t = new JTable(model);
        t.setRowHeight(30);
        t.setFont(BASE);
        t.setShowVerticalLines(false);
        t.setGridColor(new Color(226, 232, 240));
        t.setSelectionBackground(PRIMARY_LIGHT);
        t.setSelectionForeground(TEXT);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(SMALL);
        h.setBackground(new Color(241, 245, 249));
        h.setForeground(MUTED);
        return t;
    }

    public static DefaultTableModel readOnlyModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    public static Border pad(int v, int h) { return BorderFactory.createEmptyBorder(v, h, v, h); }

    // ------------------------------------------------------------ panels

    public static class GradientPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), new Color(124, 58, 237)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Four-segment password strength indicator with text label. */
    public static class StrengthBar extends JPanel {
        private int level;
        private final JLabel text = label(" ", SMALL, MUTED);
        private final JComponent bars = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color[] cols = {DANGER, DANGER, ORANGE, WARN, SUCCESS};
                int w = (getWidth() - 12) / 4;
                for (int i = 0; i < 4; i++) {
                    g2.setColor(i < level ? cols[level] : new Color(226, 232, 240));
                    g2.fillRoundRect(i * (w + 4), 0, w, getHeight(), 6, 6);
                }
                g2.dispose();
            }
        };

        public StrengthBar() {
            setLayout(new BorderLayout(0, 4));
            setOpaque(false);
            bars.setPreferredSize(new Dimension(10, 6));
            add(bars, BorderLayout.NORTH);
            add(text, BorderLayout.CENTER);
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        }

        public void attach(JPasswordField field) {
            field.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                void update() {
                    char[] p = field.getPassword();
                    level = p.length == 0 ? 0 : loginsystem.service.PasswordUtil.strength(p);
                    text.setText(p.length == 0 ? " " : "Strength: " + loginsystem.service.PasswordUtil.STRENGTH_LABELS[level]);
                    java.util.Arrays.fill(p, '\0');
                    bars.repaint();
                }
                public void insertUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void removeUpdate(javax.swing.event.DocumentEvent e) { update(); }
                public void changedUpdate(javax.swing.event.DocumentEvent e) { update(); }
            });
        }
    }
}
