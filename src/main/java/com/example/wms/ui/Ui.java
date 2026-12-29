package com.example.wms.ui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Swing 通用界面工具：统一字体、按钮、表格、提示框样式。
 */
public final class Ui {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Ui() {
    }

    public static void setupLookAndFeel() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", Theme.font(Font.PLAIN, 14));
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("OptionPane.messageFont", Theme.font(Font.PLAIN, 14));
        UIManager.put("OptionPane.buttonFont", Theme.font(Font.PLAIN, 14));
        UIManager.put("Table.selectionBackground", Theme.SELECTED);
        UIManager.put("Table.selectionForeground", Theme.TEXT);
    }

    public static JButton primaryButton(String text) {
        return button(text,
                "arc: 10; background: #2563EB; foreground: #FFFFFF; hoverBackground: #1D4ED8; " +
                        "pressedBackground: #1E40AF; borderWidth: 0; focusWidth: 0; innerFocusWidth: 0;");
    }

    public static JButton secondaryButton(String text) {
        return button(text,
                "arc: 10; background: #FFFFFF; foreground: #334155; hoverBackground: #F8FAFC; " +
                        "pressedBackground: #F1F5F9; borderColor: #CBD5E1; borderWidth: 1; " +
                        "focusWidth: 0; innerFocusWidth: 0;");
    }

    public static JButton dangerButton(String text) {
        return button(text,
                "arc: 10; background: #FFF1F2; foreground: #BE123C; hoverBackground: #FFE4E6; " +
                        "pressedBackground: #FECDD3; borderColor: #FECDD3; borderWidth: 1; " +
                        "focusWidth: 0; innerFocusWidth: 0;");
    }

    private static JButton button(String text, String style) {
        JButton button = new JButton(text);
        button.setFont(Theme.font(Font.BOLD, 14));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.putClientProperty(FlatClientProperties.STYLE, style);
        button.setMargin(new Insets(6, 16, 6, 16));
        FontMetrics fm = button.getFontMetrics(button.getFont());
        button.setPreferredSize(new Dimension(Math.max(96, fm.stringWidth(text) + 64), 36));
        return button;
    }

    public static JTextField searchField(String hint) {
        JTextField field = new JTextField();
        field.setFont(Theme.font(Font.PLAIN, 14));
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, hint);
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderColor: #CBD5E1; focusedBorderColor: #2563EB; background: #FFFFFF;");
        field.setPreferredSize(new Dimension(360, 36));
        return field;
    }

    public static JTextField formTextField() {
        JTextField field = new JTextField();
        field.setFont(Theme.font(Font.PLAIN, 14));
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderColor: #CBD5E1; focusedBorderColor: #2563EB; background: #FFFFFF;");
        field.setPreferredSize(new Dimension(380, 36));
        return field;
    }

    public static JPasswordField passwordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(Theme.font(Font.PLAIN, 14));
        field.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; borderColor: #CBD5E1; focusedBorderColor: #2563EB; background: #FFFFFF;");
        return field;
    }

    public static <T> JComboBox<T> comboBox(List<T> items) {
        JComboBox<T> box = new JComboBox<>();
        for (T item : items) {
            box.addItem(item);
        }
        box.setFont(Theme.font(Font.PLAIN, 14));
        box.setPreferredSize(new Dimension(380, 36));
        box.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        return box;
    }

    public static JTextArea textArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(Theme.font(Font.PLAIN, 14));
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(Color.WHITE);
        area.setForeground(Theme.TEXT);
        area.setBorder(new EmptyBorder(7, 10, 7, 10));
        return area;
    }

    public static JScrollPane textAreaScroll(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(380, 86));
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    public static JScrollPane scrollPane(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBackground(Color.WHITE);
        return scroll;
    }

    public static JPanel pageHeader(String title, String subtitle, JComponent... actions) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.font(Font.BOLD, 24));
        titleLabel.setForeground(Theme.TEXT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.font(Font.PLAIN, 13));
        subtitleLabel.setForeground(Theme.MUTED);
        subtitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        titles.add(titleLabel);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitleLabel);
        header.add(titles, BorderLayout.WEST);

        if (actions != null && actions.length > 0) {
            JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actionPanel.setOpaque(false);
            for (JComponent action : actions) {
                actionPanel.add(action);
            }
            header.add(actionPanel, BorderLayout.EAST);
        }
        return header;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(42);
        table.setShowGrid(false);
        table.setShowHorizontalLines(false);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowSelectionAllowed(true);
        table.setColumnSelectionAllowed(false);
        table.setBackground(Color.WHITE);
        table.setForeground(Theme.TEXT);
        table.setSelectionBackground(Theme.SELECTED);
        table.setSelectionForeground(Theme.TEXT);
        table.setFont(Theme.font(Font.PLAIN, 13));
        table.setBorder(BorderFactory.createEmptyBorder());

        StripedRenderer renderer = new StripedRenderer();
        table.setDefaultRenderer(Object.class, renderer);
        table.setDefaultRenderer(String.class, renderer);
        table.setDefaultRenderer(Number.class, renderer);

        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new HeaderRenderer());
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(new MatteBorder(0, 0, 1, 0, Theme.BORDER));
    }

    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length && i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    public static String formatDateTime(LocalDateTime time) {
        return time == null ? "" : DATE_TIME_FORMATTER.format(time);
    }

    public static String formatWeight(java.math.BigDecimal weight) {
        return weight == null ? "0.00" : weight.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "提示", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "操作失败", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String message, String title) {
        int result = JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return result == JOptionPane.YES_OPTION;
    }

    private static class StripedRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
            setOpaque(true);
            setFont(Theme.font(Font.PLAIN, 13));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setForeground(Theme.TEXT);
            if (isSelected) {
                setBackground(Theme.SELECTED);
            } else {
                setBackground(row % 2 == 0 ? Color.WHITE : Theme.ROW_ALT);
            }
            setHorizontalAlignment(value instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            return this;
        }
    }

    private static class HeaderRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(Theme.TABLE_HEADER);
            setForeground(Theme.MUTED);
            setFont(Theme.font(Font.BOLD, 13));
            setBorder(new EmptyBorder(0, 14, 0, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            return this;
        }
    }
}
