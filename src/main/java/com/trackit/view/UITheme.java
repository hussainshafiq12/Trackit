package com.trackit.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Centralized Modern FinTech Minimalist UI theme and styled Swing components.
 */
public class UITheme {

    // --- Modern FinTech Minimalist Palette (Monarch / Wise / Stripe inspired) ---
    public static final Color BG_COLOR = new Color(246, 248, 250);       // Warm Alabaster Canvas
    public static final Color SIDEBAR_COLOR = new Color(17, 24, 39);     // Deep Obsidian Slate
    public static final Color SIDEBAR_SURFACE = new Color(30, 41, 59);   // Elevated Slate Pill
    public static final Color SIDEBAR_MUTED = new Color(148, 163, 184);  // Slate 400
    public static final Color CARD_BG = Color.WHITE;

    public static final Color PRIMARY_COLOR = new Color(5, 150, 105);    // Rich Emerald (#059669)
    public static final Color PRIMARY_HOVER = new Color(4, 120, 87);     // Deep Emerald (#047857)
    public static final Color PRIMARY_SOFT = new Color(236, 253, 245);   // Soft Mint Tint (#ECFDF5)
    public static final Color ACCENT_COLOR = new Color(79, 70, 229);     // Soft Indigo (#4F46E5)
    public static final Color ACCENT_SOFT = new Color(238, 242, 255);    // Soft Indigo Tint

    public static final Color TEXT_DARK = new Color(15, 23, 42);         // Slate 900
    public static final Color TEXT_SECONDARY = new Color(51, 65, 85);    // Slate 700
    public static final Color TEXT_MUTED = new Color(100, 116, 139);     // Slate 500
    public static final Color BORDER_COLOR = new Color(226, 232, 240);   // Slate 200 Hairline
    public static final Color BORDER_STRONG = new Color(203, 213, 225);  // Slate 300 Control Border

    public static final Color SUCCESS = new Color(16, 185, 129);       // Emerald 500
    public static final Color SUCCESS_SOFT = new Color(236, 253, 245);
    public static final Color WARNING = new Color(245, 158, 11);       // Amber 500
    public static final Color WARNING_SOFT = new Color(255, 251, 235);
    public static final Color DANGER = new Color(220, 38, 38);         // Soft Coral Red (#DC2626)
    public static final Color DANGER_SOFT = new Color(254, 242, 242);
    public static final Color DANGER_BORDER = new Color(254, 202, 202);
    public static final Color INFO = new Color(2, 132, 199);           // Sky 600
    public static final Color INFO_SOFT = new Color(240, 249, 255);

    // Fonts - Cross-platform clean sans hierarchy
    public static final String FONT_FAMILY = resolveUiFontFamily();
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 24);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 16);
    public static final Font FONT_REGULAR = new Font(FONT_FAMILY, Font.PLAIN, 14);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_HUGE = new Font(FONT_FAMILY, Font.BOLD, 30);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_CAPTION = new Font(FONT_FAMILY, Font.BOLD, 12);

    private static String resolveUiFontFamily() {
        try {
            if (GraphicsEnvironment.isHeadless()) {
                return Font.SANS_SERIF;
            }
            Set<String> available = new HashSet<>(Arrays.asList(
                    GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
            for (String candidate : new String[]{"Inter", "SF Pro Text", "Segoe UI", "Helvetica Neue", "Arial"}) {
                if (available.contains(candidate)) {
                    return candidate;
                }
            }
        } catch (Throwable ignored) {
            // Fallback cleanly in restricted/headless environments
        }
        return Font.SANS_SERIF;
    }

    public static void applyLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        UIManager.put("Panel.background", BG_COLOR);
        UIManager.put("OptionPane.background", CARD_BG);
        UIManager.put("OptionPane.messageForeground", TEXT_DARK);
        UIManager.put("Label.font", FONT_REGULAR);
        UIManager.put("Button.font", FONT_BOLD);
        UIManager.put("TextField.font", FONT_REGULAR);
        UIManager.put("PasswordField.font", FONT_REGULAR);
        UIManager.put("ComboBox.font", FONT_REGULAR);
        UIManager.put("Table.font", FONT_REGULAR);
        UIManager.put("TableHeader.font", FONT_CAPTION);
    }

    /** Flat elevated card panel with clean rounded hairline border. */
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color bgColor;
        private Color strokeColor;

        public RoundedPanel(int radius, Color bgColor) {
            this(radius, bgColor, BORDER_COLOR);
        }

        public RoundedPanel(int radius, Color bgColor, Color strokeColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.strokeColor = strokeColor;
            setOpaque(false);
        }

        public void setBgColor(Color bgColor) {
            this.bgColor = bgColor;
            repaint();
        }

        public void setStrokeColor(Color strokeColor) {
            this.strokeColor = strokeColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Subtle ambient lift
            g2.setColor(new Color(15, 23, 42, 8));
            g2.fillRoundRect(1, 2, getWidth() - 2, getHeight() - 2, radius, radius);

            // Clean card surface
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 2, radius, radius);

            // Crisp 1px hairline border
            if (strokeColor != null) {
                g2.setColor(strokeColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 3, radius, radius);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Modern pill/rounded button with hover states, optional outline, and active sidebar indicator. */
    public static class ModernButton extends JButton {
        private Color normalBg;
        private Color hoverBg;
        private Color normalFg;
        private Color borderColor;
        private Color accentBarColor;
        private boolean isHovered = false;
        private boolean active = false;
        private final int radius;

        public ModernButton(String text, Color bg, Color hover, Color fg) {
            this(text, bg, hover, fg, null, 10);
        }

        public ModernButton(String text, Color bg, Color hover, Color fg, Color borderColor, int radius) {
            super(text);
            this.normalBg = bg;
            this.hoverBg = hover;
            this.normalFg = fg;
            this.borderColor = borderColor;
            this.radius = radius;

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(fg);
            setFont(FONT_BOLD);
            setIconTextGap(8);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(9, 16, 9, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        isHovered = true;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    isHovered = false;
                    repaint();
                }
            });
        }

        public void setActive(boolean active, Color activeBg, Color activeFg, Color accentBar) {
            this.active = active;
            this.normalBg = activeBg;
            this.normalFg = activeFg;
            this.accentBarColor = accentBar;
            setForeground(activeFg);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fill = !isEnabled()
                    ? new Color(normalBg.getRed(), normalBg.getGreen(), normalBg.getBlue(), 120)
                    : (isHovered ? hoverBg : normalBg);

            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }

            if (active && accentBarColor != null) {
                g2.setColor(accentBarColor);
                g2.fillRoundRect(3, 8, 3, Math.max(8, getHeight() - 16), 3, 3);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static ModernButton createPrimaryButton(String text) {
        return new ModernButton(text, PRIMARY_COLOR, PRIMARY_HOVER, Color.WHITE, null, 10);
    }

    public static ModernButton createSecondaryButton(String text) {
        return new ModernButton(text, Color.WHITE, new Color(241, 245, 249), TEXT_DARK, BORDER_STRONG, 10);
    }

    public static ModernButton createSoftDangerButton(String text) {
        return new ModernButton(text, DANGER_SOFT, new Color(254, 226, 226), DANGER, DANGER_BORDER, 10);
    }

    public static ModernButton createDangerButton(String text) {
        return createSoftDangerButton(text);
    }

    public static ModernButton createSidebarButton(String text) {
        ModernButton btn = new ModernButton(text, SIDEBAR_COLOR, SIDEBAR_SURFACE, SIDEBAR_MUTED, null, 10);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 14));
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setIconTextGap(10);
        return btn;
    }

    public static JTextField createStyledTextField() {
        JTextField field = new JTextField();
        styleTextInput(field);
        return field;
    }

    public static JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        styleTextInput(field);
        return field;
    }

    private static void styleTextInput(JTextField field) {
        field.setFont(FONT_REGULAR);
        field.setForeground(TEXT_DARK);
        field.setBackground(Color.WHITE);
        field.setCaretColor(PRIMARY_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_STRONG, 1, true),
                new EmptyBorder(9, 12, 9, 12)
        ));
    }

    /** Styles JComboBox cleanly without dated Aqua beveled chrome. */
    public static <T> void styleComboBox(JComboBox<T> combo) {
        combo.setFont(FONT_REGULAR);
        combo.setForeground(TEXT_DARK);
        combo.setBackground(Color.WHITE);
        combo.setFocusable(false);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_STRONG, 1, true));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton("▾");
                arrow.setFont(new Font(FONT_FAMILY, Font.PLAIN, 12));
                arrow.setForeground(TEXT_MUTED);
                arrow.setBackground(Color.WHITE);
                arrow.setBorder(new EmptyBorder(0, 6, 0, 8));
                arrow.setContentAreaFilled(false);
                arrow.setFocusPainted(false);
                return arrow;
            }
        });
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                lbl.setFont(FONT_REGULAR);
                if (isSelected) {
                    lbl.setBackground(PRIMARY_SOFT);
                    lbl.setForeground(PRIMARY_HOVER);
                } else {
                    lbl.setBackground(Color.WHITE);
                    lbl.setForeground(TEXT_DARK);
                }
                return lbl;
            }
        });
    }

    /** Styles JTable with a flat minimalist header (eliminating Aqua dividers) and clean rows. */
    public static void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(48);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(241, 245, 249));
        table.setSelectionBackground(PRIMARY_SOFT);
        table.setSelectionForeground(TEXT_DARK);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_DARK);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 42));
        header.setBackground(new Color(248, 250, 252));
        header.setDefaultRenderer(new FlatHeaderRenderer());
    }

    /** Custom flat header renderer removing native Aqua beveled column separators. */
    public static class FlatHeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setOpaque(true);
            lbl.setBackground(new Color(248, 250, 252));
            lbl.setForeground(TEXT_MUTED);
            lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR),
                    new EmptyBorder(0, 14, 0, 14)
            ));
            return lbl;
        }
    }

    /** Soft category/type pill badge renderer for clean FinTech tables. */
    public static class PillCellRenderer extends DefaultTableCellRenderer {
        private final boolean tintByValue;

        public PillCellRenderer(boolean tintByValue) {
            this.tintByValue = tintByValue;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            JPanel wrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 11));
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? PRIMARY_SOFT : Color.WHITE);

            String text = value != null ? value.toString() : "";
            Color[] colors = tintByValue ? resolvePillColors(text) : new Color[]{new Color(241, 245, 249), TEXT_SECONDARY};

            JLabel pill = new JLabel(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(colors[0]);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setForeground(colors[1]);
            pill.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
            pill.setBorder(new EmptyBorder(4, 10, 4, 10));

            wrapper.add(pill);
            return wrapper;
        }

        private Color[] resolvePillColors(String text) {
            String lower = text.toLowerCase();
            if (lower.contains("shared") || lower.contains("group")) {
                return new Color[]{ACCENT_SOFT, ACCENT_COLOR};
            }
            if (lower.contains("personal")) {
                return new Color[]{new Color(241, 245, 249), TEXT_SECONDARY};
            }
            if (lower.contains("food") || lower.contains("dinner") || lower.contains("dining") || lower.contains("grocer")) {
                return new Color[]{WARNING_SOFT, new Color(180, 83, 9)};
            }
            if (lower.contains("travel") || lower.contains("transport") || lower.contains("flight")) {
                return new Color[]{INFO_SOFT, INFO};
            }
            if (lower.contains("health") || lower.contains("medical")) {
                return new Color[]{PRIMARY_SOFT, PRIMARY_HOVER};
            }
            return new Color[]{new Color(241, 245, 249), TEXT_SECONDARY};
        }
    }

    public static void showMessage(Component parent, String message, String title, int type) {
        JOptionPane.showMessageDialog(parent, message, title, type);
    }

    public static int showConfirm(Component parent, String message, String title) {
        return JOptionPane.showConfirmDialog(parent, message, title, JOptionPane.YES_NO_OPTION);
    }
}
