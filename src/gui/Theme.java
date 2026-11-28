package gui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public final class Theme {

    // Core Palette matching reference glassmorphism design
    public static final Color BG_DEEP_NAVY = new Color(18, 22, 46);
    public static final Color BG_DARK_PLUM = new Color(34, 20, 48);
    public static final Color GLOW_CRIMSON = new Color(135, 34, 58, 155);
    public static final Color GLOW_PERIWINKLE = new Color(164, 188, 245, 195);
    public static final Color GLOW_INDIGO = new Color(78, 98, 196, 130);

    public static final Color BTN_GRAD_LEFT = new Color(76, 16, 48);
    public static final Color BTN_GRAD_RIGHT = new Color(84, 104, 206);
    public static final Color BTN_SECONDARY = new Color(255, 255, 255, 28);

    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);
    public static final Color TEXT_MUTED = new Color(216, 222, 238, 190);
    public static final Color LINE_COLOR = new Color(235, 240, 255, 175);
    public static final Color LINE_FOCUS = new Color(180, 205, 255, 255);

    private Theme() {
    }

    public static class MeshBackgroundPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = Math.max(getWidth(), 1);
            int h = Math.max(getHeight(), 1);

            GradientPaint base = new GradientPaint(0, 0, BG_DARK_PLUM, w, h, BG_DEEP_NAVY);
            g2.setPaint(base);
            g2.fillRect(0, 0, w, h);

            float topRadius = Math.max(w, h) * 0.58f;
            RadialGradientPaint crimsonGlow = new RadialGradientPaint(
                    new Point2D.Float(w * 0.52f, h * 0.14f),
                    topRadius,
                    new float[]{0.0f, 0.55f, 1.0f},
                    new Color[]{GLOW_CRIMSON, new Color(95, 28, 56, 65), new Color(34, 20, 48, 0)}
            );
            g2.setPaint(crimsonGlow);
            g2.fillRect(0, 0, w, h);

            float bottomRadius = Math.max(w, h) * 0.65f;
            RadialGradientPaint blueGlow = new RadialGradientPaint(
                    new Point2D.Float(w * 0.78f, h * 0.88f),
                    bottomRadius,
                    new float[]{0.0f, 0.48f, 1.0f},
                    new Color[]{GLOW_PERIWINKLE, GLOW_INDIGO, new Color(18, 22, 46, 0)}
            );
            g2.setPaint(blueGlow);
            g2.fillRect(0, 0, w, h);

            g2.dispose();
        }
    }

    public static class GlassCardPanel extends JPanel {
        private final int arc;

        public GlassCardPanel(int arc) {
            this.arc = arc;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            RoundRectangle2D shape = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc);

            GradientPaint glassFill = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 26),
                    w, h, new Color(210, 225, 255, 58)
            );
            g2.setPaint(glassFill);
            g2.fill(shape);

            g2.setStroke(new BasicStroke(1.1f));
            g2.setPaint(new GradientPaint(
                    0, 0, new Color(255, 255, 255, 55),
                    w, h, new Color(220, 232, 255, 95)
            ));
            g2.draw(shape);

            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class AvatarBadge extends JPanel {
        public AvatarBadge() {
            setOpaque(false);
            setPreferredSize(new Dimension(104, 104));
            setMaximumSize(new Dimension(104, 104));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int size = Math.min(getWidth(), getHeight()) - 4;
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setColor(new Color(255, 255, 255, 42));
            g2.fill(new Ellipse2D.Double(x, y, size, size));

            g2.setClip(new Ellipse2D.Double(x, y, size, size));

            g2.setColor(new Color(255, 255, 255, 88));
            double headW = size * 0.34;
            double headH = size * 0.38;
            double headX = x + (size - headW) / 2.0;
            double headY = y + size * 0.19;
            g2.fill(new Ellipse2D.Double(headX, headY, headW, headH));

            double bodyW = size * 0.72;
            double bodyH = size * 0.48;
            double bodyX = x + (size - bodyW) / 2.0;
            double bodyY = y + size * 0.62;
            g2.fill(new Arc2D.Double(bodyX, bodyY, bodyW, bodyH, 0, 180, Arc2D.CHORD));

            g2.dispose();
        }
    }

    public static class GlassTextField extends JTextField {
        private final String placeholder;
        private final IconType iconType;
        private boolean focused = false;

        public enum IconType { USER, LOCK, NONE }

        public GlassTextField(String placeholder, IconType iconType) {
            this.placeholder = placeholder;
            this.iconType = iconType;
            setOpaque(false);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            int leftPad = (iconType == IconType.NONE) ? 6 : 34;
            setBorder(new EmptyBorder(6, leftPad, 8, 6));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            if (iconType != IconType.NONE) {
                drawFieldIcon(g2, iconType, 6, (getHeight() - 16) / 2);
            }

            g2.setColor(focused ? LINE_FOCUS : LINE_COLOR);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1.2f));
            g2.drawLine(2, getHeight() - 2, getWidth() - 2, getHeight() - 2);

            g2.dispose();
            super.paintComponent(g);

            if (getText().isEmpty()) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gText.setFont(getFont());
                gText.setColor(TEXT_MUTED);
                Insets insets = getInsets();
                int textY = (getHeight() + gText.getFontMetrics().getAscent() - gText.getFontMetrics().getDescent()) / 2 - 1;
                gText.drawString(placeholder, insets.left, textY);
                gText.dispose();
            }
        }
    }

    public static class GlassPasswordField extends JPasswordField {
        private final String placeholder;
        private boolean focused = false;

        public GlassPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setOpaque(false);
            setForeground(TEXT_PRIMARY);
            setCaretColor(TEXT_PRIMARY);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(new EmptyBorder(8, 34, 10, 8));

            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    focused = true;
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    focused = false;
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            drawFieldIcon(g2, GlassTextField.IconType.LOCK, 6, (getHeight() - 16) / 2);

            g2.setColor(focused ? LINE_FOCUS : LINE_COLOR);
            g2.setStroke(new BasicStroke(focused ? 1.8f : 1.2f));
            g2.drawLine(2, getHeight() - 2, getWidth() - 2, getHeight() - 2);

            g2.dispose();
            super.paintComponent(g);

            if (getPassword().length == 0) {
                Graphics2D gText = (Graphics2D) g.create();
                gText.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                gText.setFont(getFont());
                gText.setColor(TEXT_MUTED);
                Insets insets = getInsets();
                int textY = (getHeight() + gText.getFontMetrics().getAscent() - gText.getFontMetrics().getDescent()) / 2 - 1;
                gText.drawString(placeholder, insets.left, textY);
                gText.dispose();
            }
        }
    }

    private static void drawFieldIcon(Graphics2D g2, GlassTextField.IconType type, int x, int y) {
        g2.setColor(new Color(248, 250, 252, 230));
        if (type == GlassTextField.IconType.USER) {
            g2.fillRoundRect(x, y + 3, 16, 11, 3, 3);
            g2.setColor(new Color(55, 42, 82));
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawLine(x + 2, y + 5, x + 8, y + 9);
            g2.drawLine(x + 14, y + 5, x + 8, y + 9);
        } else if (type == GlassTextField.IconType.LOCK) {
            g2.setStroke(new BasicStroke(1.8f));
            g2.drawArc(x + 3, y, 10, 10, 0, 180);
            g2.fillRoundRect(x + 1, y + 6, 14, 10, 3, 3);
            g2.setColor(new Color(55, 42, 82));
            g2.fillOval(x + 7, y + 9, 2, 4);
        }
    }

    public static class GradientPillButton extends JButton {
        private final boolean primaryGradient;

        public GradientPillButton(String text, boolean primaryGradient) {
            super(text);
            this.primaryGradient = primaryGradient;
            setForeground(TEXT_PRIMARY);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D pill = new RoundRectangle2D.Float(0, 0, w, h, 22, 22);

            if (primaryGradient) {
                Color left = getModel().isRollover() ? BTN_GRAD_LEFT.brighter() : BTN_GRAD_LEFT;
                Color right = getModel().isRollover() ? BTN_GRAD_RIGHT.brighter() : BTN_GRAD_RIGHT;
                g2.setPaint(new GradientPaint(0, 0, left, w, 0, right));
                g2.fill(pill);
            } else {
                g2.setComposite(AlphaComposite.SrcOver);
                g2.setColor(getModel().isRollover() ? new Color(255, 255, 255, 48) : BTN_SECONDARY);
                g2.fill(pill);
                g2.setColor(new Color(255, 255, 255, 70));
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 22, 22));
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Styles a JComboBox with fully opaque dark colors so Swing never leaves
     * background-bleed artifacts while matching the plum/indigo theme.
     */
    public static <E> void styleGlassComboBox(JComboBox<E> comboBox) {
        Color solidBg = new Color(36, 31, 68);
        Color solidHover = new Color(76, 94, 188);

        comboBox.setOpaque(true);
        comboBox.setBackground(solidBg);
        comboBox.setForeground(TEXT_PRIMARY);
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setFocusable(false);
        comboBox.setBorder(BorderFactory.createLineBorder(new Color(180, 205, 255, 140), 1));

        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                lbl.setOpaque(true);
                lbl.setBackground(isSelected ? solidHover : solidBg);
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setBorder(new EmptyBorder(6, 10, 6, 10));
                return lbl;
            }
        });
    }

    public static void styleGlassTable(JTable table, JScrollPane scrollPane) {
        table.setOpaque(true);
        table.setBackground(new Color(24, 22, 48));
        table.setForeground(TEXT_PRIMARY);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(255, 255, 255, 28));
        table.setSelectionBackground(new Color(84, 104, 206));
        table.setSelectionForeground(Color.WHITE);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                lbl.setBackground(new Color(38, 28, 66));
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(255, 255, 255, 70)),
                        new EmptyBorder(0, 8, 0, 8)
                ));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        tbl, value, isSelected, hasFocus, row, column);
                lbl.setOpaque(true);
                if (isSelected) {
                    lbl.setBackground(new Color(84, 104, 206));
                } else {
                    lbl.setBackground(row % 2 == 0
                            ? new Color(24, 22, 48)
                            : new Color(32, 29, 62));
                }
                lbl.setForeground(TEXT_PRIMARY);
                lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                lbl.setBorder(new EmptyBorder(0, 8, 0, 8));
                return lbl;
            }
        });

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(true);
        scrollPane.getViewport().setBackground(new Color(24, 22, 48));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 45), 1));
    }
}