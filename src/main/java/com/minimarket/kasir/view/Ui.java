package com.minimarket.kasir.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import java.awt.LayoutManager;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableModel;

public final class Ui {
    static final String STUDENT = "25210098 - Sulmawati Katili";
    static final Color NAVY = new Color(31, 48, 69);
    static final Color BLUE = new Color(42, 105, 163);
    static final Color BACKGROUND = new Color(244, 247, 250);
    static final Color SURFACE = Color.WHITE;
    static final Color BORDER = new Color(222, 229, 236);
    static final Color TEXT = new Color(42, 52, 64);
    static final Color MUTED = new Color(105, 117, 130);

    private Ui() { }

    static String title(String name) { return name + " - " + STUDENT; }

    public static void installDefaults() {
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", SURFACE);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Button.foreground", NAVY);
        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.disabledText", MUTED);
        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.selected", SURFACE);
        UIManager.put("TabbedPane.contentAreaColor", SURFACE);
        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
        UIManager.put("Table.selectionBackground", new Color(220, 235, 248));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", new Color(235, 240, 245));
        UIManager.put("TableHeader.foreground", NAVY);
        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("PasswordField.background", SURFACE);
        UIManager.put("PasswordField.foreground", TEXT);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("TextArea.foreground", TEXT);
    }

    static void prepareFrame(JFrame frame, String name) {
        frame.setTitle(title(name));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.getContentPane().setBackground(BACKGROUND);
    }

    static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        panel.setBackground(BACKGROUND);
        return panel;
    }

    static JPanel cardPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        return panel;
    }

    static JButton button(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 12f));
        button.setForeground(NAVY);
        button.setBackground(SURFACE);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(8, 13, 8, 13)));
        button.setMargin(new Insets(2, 4, 2, 4));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        return button;
    }

    static JButton primaryButton(String text) {
        JButton button = button(text);
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return button;
    }

    static DefaultTableModel tableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
    }

    static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BACKGROUND);
        table.setSelectionBackground(new Color(220, 235, 248));
        table.setSelectionForeground(TEXT);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD, 12f));
        table.getTableHeader().setPreferredSize(new java.awt.Dimension(0, 34));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    static JScrollPane scroll(JTable table) {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(SURFACE);
        return scroll;
    }

    static void error(Component parent, Exception exception) {
        JOptionPane.showMessageDialog(parent, exception.getMessage(),
                title("Terjadi Kesalahan"), JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, title("Informasi"), JOptionPane.INFORMATION_MESSAGE);
    }

    static int confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title("Konfirmasi"),
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
    }

    static void setHeader(JPanel parent, String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(3, 3));
        header.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 23f));
        heading.setForeground(NAVY);
        JLabel subheading = new JLabel(subtitle);
        subheading.setForeground(MUTED);
        header.add(heading, BorderLayout.NORTH);
        header.add(subheading, BorderLayout.SOUTH);
        parent.add(header, BorderLayout.NORTH);
    }

    static JTextField field(int columns) {
        JTextField field = new JTextField(columns);
        styleInput(field);
        return field;
    }

    static void styleInput(JTextField field) {
        Border outline = BorderFactory.createLineBorder(BORDER);
        field.setBorder(BorderFactory.createCompoundBorder(outline,
                BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        field.setForeground(TEXT);
    }

    static JLabel sectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
        return label;
    }
}
