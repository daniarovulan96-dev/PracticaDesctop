package ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiStyle {

    private UiStyle() {
    }

    public static JPanel cardPanel() {
        JPanel p = new JPanel();
        p.setBackground(UiTheme.CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(24, 28, 24, 28)
        ));
        return p;
    }

    public static JLabel titleLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(UiTheme.FONT_TITLE);
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    public static JLabel subtitleLabel(String text) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(UiTheme.FONT_SMALL);
        l.setForeground(UiTheme.TEXT_MUTED);
        return l;
    }

    public static JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.FONT_BODY);
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    public static JTextField textField(int cols) {
        JTextField f = new JTextField(cols);
        f.setFont(UiTheme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return f;
    }

    public static JPasswordField passwordField(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setFont(UiTheme.FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(UiTheme.BORDER, 1, true),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return f;
    }

    public static JButton primaryButton(String text) {
        return styledButton(text, UiTheme.PRIMARY, UiTheme.PRIMARY_DK, Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return styledButton(text, UiTheme.BG, UiTheme.BORDER, UiTheme.TEXT);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, UiTheme.DANGER, new Color(185, 28, 28), Color.WHITE);
    }

    private static JButton styledButton(String text, Color bg, Color hover, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(UiTheme.FONT_BTN);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 20, 10, 20));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    public static JButton sidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UiTheme.FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setBackground(UiTheme.SIDEBAR);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(14, 24, 14, 24));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!Boolean.TRUE.equals(btn.getClientProperty("active"))) {
                    btn.setBackground(UiTheme.SIDEBAR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!Boolean.TRUE.equals(btn.getClientProperty("active"))) {
                    btn.setBackground(UiTheme.SIDEBAR);
                }
            }
        });
        return btn;
    }

    public static void setSidebarActive(JButton btn, boolean active) {
        btn.putClientProperty("active", active);
        btn.setBackground(active ? UiTheme.SIDEBAR_ACTIVE : UiTheme.SIDEBAR);
        btn.setFont(active ? UiTheme.FONT_BTN : UiTheme.FONT_BODY);
    }

    public static void styleTable(JTable table) {
        table.setFont(UiTheme.FONT_BODY);
        table.setRowHeight(42);
        table.setGridColor(UiTheme.BORDER);
        table.setSelectionBackground(UiTheme.ROW_SELECT);
        table.setSelectionForeground(UiTheme.TEXT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(false);
        table.setFillsViewportHeight(true);
        table.setFocusable(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setFont(UiTheme.FONT_BTN);
        header.setBackground(UiTheme.BG);
        header.setForeground(UiTheme.TEXT);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, UiTheme.BORDER));
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 45));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focused, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, value, selected, focused, row, col);
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? UiTheme.ROW_EVEN : UiTheme.ROW_ODD);
                }
                setBorder(new EmptyBorder(0, 16, 0, 16));
                setVerticalAlignment(SwingConstants.CENTER);
                return c;
            }
        });
    }

    public static JScrollPane scrollPane(JComponent content) {
        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(BorderFactory.createLineBorder(UiTheme.BORDER));
        sp.getViewport().setBackground(UiTheme.CARD);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    public static JPanel statCard(String title, String value, Color accent) {
        JPanel card = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 8));
        card.setBackground(UiTheme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        new LineBorder(UiTheme.BORDER, 1, true),
                        new EmptyBorder(16, 20, 16, 20)
                )
        ));
        JPanel text = new JPanel(new java.awt.GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UiTheme.FONT_SMALL);
        t.setForeground(UiTheme.TEXT_MUTED);
        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 28));
        v.setForeground(UiTheme.TEXT);
        text.add(t);
        text.add(v);
        card.add(text);
        return card;
    }
}
