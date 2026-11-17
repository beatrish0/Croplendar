package ui;

import model.TaskStatus;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.Locale;

final class Theme {
    static final Color SPRUCE = new Color(0x314025);
    static final Color COFFEE = new Color(0x2F1D15);
    static final Color PLATINUM = new Color(0xF0EFEF);
    static final Color ALMOND = new Color(0xBE8A60);
    static final Color ALMOND_HOVER = new Color(0xCB9D77);
    static final Color GREEN = new Color(0x5B8C3E);
    static final Color AMBER = new Color(0xD9A441);
    static final Color BRICK = new Color(0xB5483A);
    static final Color PAPER = Color.WHITE;
    static final Color MUTED = new Color(0x6B5B52);
    static final Color LINE = new Color(0xE0DAD3);
    static final Color FIELD_LINE = new Color(0xCFC8C0);
    static final Color STRIPE = new Color(0xF7F6F3);
    static final Color SELECTION = new Color(0xE6E9DD);
    static final Color HOVER = new Color(0x3F5230);
    static final Color DANGER_HOVER = new Color(0x963B31);
    static final Color DISABLED_TEXT = new Color(0x9A8F87);

    static final int XS = 4;
    static final int SMALL = 8;
    static final int MEDIUM = 12;
    static final int LARGE = 16;
    static final int SECTION = 20;
    static final int PAGE = 24;
    static final int RADIUS = 12;
    static final int NAV_HEIGHT = 44;
    static final int ROW_HEIGHT = 32;
    static final int FIELD_HEIGHT = 36;
    static final int SIDEBAR_WIDTH = 220;
    static final int DIALOG_WIDTH = 400;
    static final int CHART_ROW = 48;
    static final int CHART_MIN_WIDTH = 540;
    private static final int SCROLL_WIDTH = 12;

    private static final int TITLE_SIZE = 24;
    private static final int SECTION_SIZE = 16;
    private static final int BODY_SIZE = 14;
    private static final int CAPTION_SIZE = 12;
    private static final int METRIC_SIZE = 28;
    private static String fontFamily = Font.SANS_SERIF;

    enum ButtonStyle { PRIMARY, SECONDARY, DANGER, NAVIGATION, SELECTED, DAY, CURRENT_DAY }

    private Theme() {}

    static void install() {
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf").getMethod("setup").invoke(null);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            // The Swing look and feel is available without FlatLaf.
        }
        var available = Arrays.asList(GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        fontFamily = available.contains("Nunito Sans") ? "Nunito Sans"
                : available.contains("Segoe UI") ? "Segoe UI" : Font.SANS_SERIF;
        var defaults = UIManager.getLookAndFeelDefaults();
        for (Object key : defaults.keySet().toArray()) {
            if (defaults.get(key) instanceof Font) {
                UIManager.put(key, new FontUIResource(font(Font.PLAIN, BODY_SIZE)));
            }
        }
        for (String key : new String[]{"Label", "Panel", "CheckBox", "TextField", "PasswordField", "ComboBox", "TabbedPane"}) {
            UIManager.put(key + ".foreground", COFFEE);
        }
        for (String key : new String[]{"Panel", "CheckBox", "TabbedPane"}) {
            UIManager.put(key + ".background", PLATINUM);
        }
        UIManager.put("TabbedPane.selected", SELECTION);
        UIManager.put("TabbedPane.contentAreaColor", PLATINUM);
        UIManager.put("ProgressBar.foreground", GREEN);
        UIManager.put("ProgressBar.background", SELECTION);
        UIManager.put("ProgressBar.selectionForeground", PAPER);
        UIManager.put("ProgressBar.selectionBackground", COFFEE);
    }

    private static Font font(int style, int size) {
        return new Font(fontFamily, style, size);
    }

    static JLabel heading(String text) { return label(text, Font.BOLD, TITLE_SIZE, COFFEE); }
    static JLabel section(String text) { return label(text, Font.BOLD, SECTION_SIZE, COFFEE); }
    static JLabel caption(String text) { return label(text, Font.PLAIN, CAPTION_SIZE, MUTED); }

    private static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.putClientProperty("html.disable", Boolean.TRUE);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    static JTextArea body(String text) {
        JTextArea area = new JTextArea(text);
        area.setFont(font(Font.PLAIN, BODY_SIZE));
        area.setForeground(COFFEE);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        return area;
    }

    static String displayName(String name) {
        // Keep stored names intact and preserve mixed-case names such as McDonald.
        return Arrays.stream(name.strip().split("(?U)\\s+"))
                .map(word -> word.isEmpty() ? word
                        : new String(Character.toChars(Character.toTitleCase(word.codePointAt(0))))
                                + word.substring(Character.charCount(word.codePointAt(0))))
                .collect(java.util.stream.Collectors.joining(" "));
    }

    static JPanel card() { return new RoundedPanel(PAPER); }

    static JPanel empty(String text) {
        JPanel card = card();
        card.add(body(text));
        return card;
    }

    static JPanel metric(String label, Object value, Color ink) {
        JPanel card = card();
        card.add(caption(label), BorderLayout.NORTH);
        JLabel number = label(String.valueOf(value), Font.BOLD, METRIC_SIZE, ink);
        Dimension size = number.getPreferredSize();
        // Keep long report totals readable within equal-width cards.
        number.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override public void componentResized(java.awt.event.ComponentEvent event) {
                int points = METRIC_SIZE;
                while (points > CAPTION_SIZE && number.getFontMetrics(font(Font.BOLD, points))
                        .stringWidth(number.getText()) > number.getWidth()) points--;
                number.setFont(font(Font.BOLD, points));
                number.setToolTipText(number.getFontMetrics(number.getFont()).stringWidth(number.getText())
                        > number.getWidth() ? number.getText() : null);
            }
        });
        number.setPreferredSize(size);
        card.add(number, BorderLayout.CENTER);
        return card;
    }

    static Border padding(int all) { return new EmptyBorder(all, all, all, all); }

    private static final class RoundedPanel extends JPanel {
        private final Color fill;

        RoundedPanel(Color fill) {
            super(new BorderLayout(0, SMALL));
            this.fill = fill;
            setOpaque(false);
            setBorder(new EmptyBorder(MEDIUM, LARGE, MEDIUM, LARGE));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = smooth(graphics);
            g.setColor(fill);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 2 * RADIUS, 2 * RADIUS);
            g.setColor(LINE);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 2 * RADIUS, 2 * RADIUS);
            g.dispose();
        }
    }

    static JButton button(String text, Runnable action) { return button(text, ButtonStyle.PRIMARY, action); }
    static JButton secondary(String text, Runnable action) { return button(text, ButtonStyle.SECONDARY, action); }
    static JButton danger(String text, Runnable action) { return button(text, ButtonStyle.DANGER, action); }

    static JButton button(String text, ButtonStyle style, Runnable action) {
        JButton button = new AppButton(text, style);
        button.addActionListener(event -> action.run());
        return button;
    }

    // Keep JButton's native key bindings and accessible role, with a consistent painted surface.
    private static final class AppButton extends JButton {
        private final ButtonStyle style;

        AppButton(String text, ButtonStyle style) {
            super(text);
            this.style = style;
            boolean nav = style == ButtonStyle.NAVIGATION || style == ButtonStyle.SELECTED;
            setFont(font(Font.PLAIN, BODY_SIZE));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setBorder(new EmptyBorder(SMALL, nav ? SECTION : MEDIUM, SMALL, MEDIUM));
            if (nav) setHorizontalAlignment(SwingConstants.LEFT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            boolean nav = style == ButtonStyle.NAVIGATION || style == ButtonStyle.SELECTED;
            return new Dimension(size.width, Math.max(size.height, nav ? NAV_HEIGHT : FIELD_HEIGHT));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = smooth(graphics);
            ButtonModel model = getModel();
            boolean hover = model.isRollover() || model.isArmed();
            boolean calendar = style == ButtonStyle.DAY || style == ButtonStyle.CURRENT_DAY;
            Color bg = switch (style) {
                case PRIMARY, NAVIGATION -> hover ? HOVER : SPRUCE;
                case SELECTED -> hover ? ALMOND_HOVER : ALMOND;
                case SECONDARY, DAY -> hover ? SELECTION : PAPER;
                case CURRENT_DAY -> hover ? SELECTION : GREEN;
                case DANGER -> hover ? DANGER_HOVER : BRICK;
            };
            Color ink = switch (style) {
                case PRIMARY, NAVIGATION, DANGER -> PAPER;
                default -> COFFEE;
            };
            if (!isEnabled() && !calendar) {
                bg = LINE;
                ink = MUTED;
            }
            if (!isEnabled() && style == ButtonStyle.DAY) {
                bg = STRIPE;
                ink = MUTED;
            }
            g.setColor(bg);
            g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            if (style == ButtonStyle.SECONDARY && isEnabled()) {
                g.setColor(SPRUCE);
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, RADIUS, RADIUS);
            }
            if (hasFocus()) {
                g.setColor(ink);
                g.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, RADIUS, RADIUS);
            }
            g.setFont(getFont());
            g.setColor(ink);
            FontMetrics metrics = g.getFontMetrics();
            int left = getHorizontalAlignment() == SwingConstants.LEFT ? getInsets().left
                    : (getWidth() - metrics.stringWidth(getText())) / 2;
            g.drawString(getText(), left, (getHeight() - metrics.getHeight()) / 2 + metrics.getAscent());
            g.dispose();
        }
    }

    static <T extends JComponent> T field(T input) {
        input.setFont(font(Font.PLAIN, BODY_SIZE));
        input.setBackground(PAPER);
        input.setForeground(COFFEE);
        if (input instanceof JComboBox<?> combo) {
            combo.setUI(new BasicComboBoxUI() {
                @Override public void paintCurrentValueBackground(Graphics graphics, Rectangle bounds, boolean focused) {
                    graphics.setColor(combo.isEnabled() ? PAPER : STRIPE);
                    graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
                }

                @Override protected JButton createArrowButton() {
                    JButton arrow = new JButton() {
                        @Override protected void paintComponent(Graphics graphics) {
                            Graphics2D g = smooth(graphics);
                            int x = getWidth() / 2, y = getHeight() / 2;
                            g.setColor(SPRUCE);
                            g.drawPolyline(new int[]{x - XS, x, x + XS}, new int[]{y - 2, y + 2, y - 2}, 3);
                            g.dispose();
                        }

                        @Override public Dimension getPreferredSize() { return new Dimension(SECTION, SECTION); }
                    };
                    arrow.setContentAreaFilled(false);
                    arrow.setBorderPainted(false);
                    arrow.setFocusable(false);
                    return arrow;
                }
            });
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                        int index, boolean selected, boolean focused) {
                    super.getListCellRendererComponent(list, value, index, selected, focused);
                    putClientProperty("html.disable", Boolean.TRUE);
                    setBackground(selected && index >= 0 ? SELECTION : PAPER);
                    setForeground(COFFEE);
                    setBorder(index < 0 ? null : padding(SMALL));
                    return this;
                }
            });
        }
        setFieldBorder(input);
        input.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent event) { setFieldBorder(input); }
            @Override public void focusLost(FocusEvent event) { setFieldBorder(input); }
        });
        return input;
    }

    private static void setFieldBorder(JComponent input) {
        input.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(input.hasFocus() ? GREEN : FIELD_LINE), padding(SMALL)));
    }

    static JPanel filter(String name, JComponent input) {
        JPanel panel = new JPanel(new BorderLayout(0, XS));
        JLabel label = caption(name);
        label.setLabelFor(input);
        panel.add(label, BorderLayout.NORTH);
        panel.add(input);
        return panel;
    }

    static JPanel footer(Component... buttons) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(SMALL, 0, SMALL, 0));
        for (Component button : buttons) {
            if (panel.getComponentCount() > 0) panel.add(Box.createHorizontalStrut(SMALL));
            panel.add(button);
        }
        return panel;
    }

    static JScrollPane scroll(Component content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(padding(0));
        scroll.setViewportBorder(null);
        scroll.getViewport().setBackground(PLATINUM);
        scroll.setBackground(PLATINUM);
        styleScrollBar(scroll.getVerticalScrollBar());
        styleScrollBar(scroll.getHorizontalScrollBar());
        return scroll;
    }

    private static void styleScrollBar(JScrollBar bar) {
        bar.setUnitIncrement(LARGE);
        bar.setUI(new BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int direction) { return hiddenArrow(); }
            @Override protected JButton createIncreaseButton(int direction) { return hiddenArrow(); }

            private JButton hiddenArrow() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension());
                button.setFocusable(false);
                return button;
            }

            @Override public Dimension getPreferredSize(JComponent component) {
                return bar.getOrientation() == SwingConstants.VERTICAL
                        ? new Dimension(SCROLL_WIDTH, 0) : new Dimension(0, SCROLL_WIDTH);
            }

            @Override protected void paintTrack(Graphics graphics, JComponent component, Rectangle bounds) {
                graphics.setColor(PLATINUM);
                graphics.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override protected void paintThumb(Graphics graphics, JComponent component, Rectangle bounds) {
                if (bounds.isEmpty() || !bar.isEnabled()) return;
                Graphics2D g = smooth(graphics);
                g.setColor(isThumbRollover() || isDragging ? MUTED : DISABLED_TEXT);
                int inset = XS / 2;
                g.fillRoundRect(bounds.x + inset, bounds.y + inset, bounds.width - 2 * inset,
                        bounds.height - 2 * inset, SMALL, SMALL);
                g.dispose();
            }
        });
    }

    static JProgressBar progress(int maximum, int value, String text) {
        JProgressBar bar = new JProgressBar(0, maximum);
        bar.setUI(new BasicProgressBarUI());
        bar.setBorderPainted(false);
        bar.setValue(value);
        bar.setStringPainted(true);
        bar.setString(text);
        return bar;
    }

    static JCheckBox checkBox(String text, boolean selected) {
        JCheckBox box = new JCheckBox(text, selected);
        box.setOpaque(false);
        box.setIcon(checkIcon(false));
        box.setSelectedIcon(checkIcon(true));
        return box;
    }

    private static Icon checkIcon(boolean selected) {
        return new Icon() {
            @Override public int getIconWidth() { return BODY_SIZE; }
            @Override public int getIconHeight() { return BODY_SIZE; }
            @Override public void paintIcon(Component component, Graphics graphics, int x, int y) {
                Graphics2D g = smooth(graphics);
                g.setColor(selected ? SPRUCE : PAPER);
                g.fillRoundRect(x, y, BODY_SIZE - 1, BODY_SIZE - 1, XS, XS);
                g.setColor(component.hasFocus() ? GREEN : FIELD_LINE);
                g.drawRoundRect(x, y, BODY_SIZE - 1, BODY_SIZE - 1, XS, XS);
                if (selected) {
                    g.setColor(PAPER);
                    g.drawPolyline(new int[]{x + 3, x + 6, x + 11}, new int[]{y + 7, y + 10, y + 4}, 3);
                }
                g.dispose();
            }
        };
    }

    static JTabbedPane tabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(SMALL, MEDIUM, SMALL, MEDIUM);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
                contentBorderInsets = new Insets(SMALL, 0, 0, 0);
                tabAreaInsets = new Insets(0, 0, 0, 0);
            }

            @Override protected void paintContentBorder(Graphics graphics, int placement, int selected) {}

            @Override protected void paintTabBackground(Graphics graphics, int placement, int index,
                    int x, int y, int width, int height, boolean selected) {
                Graphics2D g = smooth(graphics);
                g.setColor(selected ? SELECTION : PAPER);
                g.fillRoundRect(x, y, width - XS, height, RADIUS, RADIUS);
                g.dispose();
            }

            @Override protected void paintTabBorder(Graphics graphics, int placement, int index,
                    int x, int y, int width, int height, boolean selected) {}

            @Override protected void paintFocusIndicator(Graphics graphics, int placement, Rectangle[] rectangles,
                    int index, Rectangle icon, Rectangle text, boolean selected) {
                if (tabs.hasFocus() && selected) {
                    graphics.setColor(GREEN);
                    graphics.drawLine(text.x, text.y + text.height + 1, text.x + text.width, text.y + text.height + 1);
                }
            }
        });
        return tabs;
    }

    static JScrollPane verticalScroll(Component content) {
        JScrollPane scroll = scroll(content);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    static JPanel stack() { return new VerticalStack(); }

    private static final class VerticalStack extends JPanel implements Scrollable {
        VerticalStack() { setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); }

        @Override protected void addImpl(Component component, Object constraints, int index) {
            if (component instanceof JComponent item) item.setAlignmentX(Component.LEFT_ALIGNMENT);
            super.addImpl(component, constraints, index);
        }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) { return LARGE; }
        @Override public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return Math.max(LARGE, visible.height - LARGE);
        }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() { return false; }
    }

    static void addSection(JPanel stack, String title, Component content) {
        stack.add(Box.createVerticalStrut(SECTION));
        stack.add(section(title));
        stack.add(Box.createVerticalStrut(SMALL));
        stack.add(content);
    }

    static String status(TaskStatus status) {
        return status == TaskStatus.COMPLETED ? "DONE" : status.name().replace('_', ' ');
    }

    private static Color statusColor(String name) {
        return switch (name.toUpperCase(Locale.ROOT)) {
            case "DONE", "HARVESTED" -> SELECTION;
            case "OVERDUE" -> BRICK;
            case "DUE TODAY" -> AMBER;
            default -> PLATINUM;
        };
    }

    private static final class StatusChip extends JLabel {
        StatusChip() {
            setFont(font(Font.PLAIN, CAPTION_SIZE));
            setBorder(new EmptyBorder(2, SMALL, 2, SMALL));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = smooth(graphics);
            g.setColor(statusColor(getText()));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), RADIUS, RADIUS);
            g.dispose();
            super.paintComponent(graphics);
        }
    }

    static JTable table(String[] headers, Object[][] rows) {
        JTable table = new JTable(new DefaultTableModel(rows, headers) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        });
        table.setFont(font(Font.PLAIN, BODY_SIZE));
        table.setRowHeight(ROW_HEIGHT);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(COFFEE);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBorder(null);
        for (int column = 0; column < headers.length; column++) {
            int width = table.getFontMetrics(font(Font.BOLD, BODY_SIZE)).stringWidth(headers[column]) + 2 * MEDIUM;
            for (int row = 0; row < Math.min(rows.length, 40); row++) {
                Object value = rows[row][column];
                if (value != null) width = Math.max(width,
                        Math.min(220, table.getFontMetrics(table.getFont()).stringWidth(value.toString()) + 2 * MEDIUM));
            }
            table.getColumnModel().getColumn(column).setPreferredWidth(width);
        }
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, false, false, row, col);
                setBackground(SPRUCE);
                setForeground(PAPER);
                setHorizontalAlignment(SwingConstants.LEFT);
                setFont(font(Font.BOLD, BODY_SIZE));
                setBorder(new EmptyBorder(SMALL, MEDIUM, SMALL, MEDIUM));
                setToolTipText(String.valueOf(value));
                return this;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            private final JPanel chipCell = new JPanel(new FlowLayout(FlowLayout.LEADING, MEDIUM, XS));
            private final StatusChip chip = new StatusChip();
            { chipCell.add(chip); }

            @Override public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBackground(selected ? SELECTION : row % 2 == 0 ? PAPER : STRIPE);
                setForeground(COFFEE);
                setBorder(new EmptyBorder(0, MEDIUM, 0, MEDIUM));
                setToolTipText(value == null ? null : value.toString());
                putClientProperty("html.disable", Boolean.TRUE);
                if ("Status".equals(t.getColumnName(col)) && value != null) {
                    chipCell.setBackground(getBackground());
                    chip.setText(value.toString());
                    chip.setForeground("OVERDUE".equals(value) ? PAPER : COFFEE);
                    return chipCell;
                }
                return this;
            }
        });
        return table;
    }

    static JPanel inlineTable(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(table.getTableHeader(), BorderLayout.NORTH);
        panel.add(table);
        return panel;
    }

    private static Graphics2D smooth(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g;
    }
}

