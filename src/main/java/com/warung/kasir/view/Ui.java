package com.warung.kasir.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

final class Ui {
    static final String STUDENT = "25210098 - Sulmawati Katili";
    static final Color NAVY = new Color(34, 52, 74);
    static final Color BLUE = new Color(49, 108, 166);

    private Ui() { }

    static String title(String name) { return name + " - " + STUDENT; }

    static void prepareFrame(JFrame frame, String name) {
        frame.setTitle(title(name));
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    }

    static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 18, 18, 18));
        panel.setBackground(new Color(246, 248, 251));
        return panel;
    }

    static JPanel panel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);
        return panel;
    }

    static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFocusPainted(false);
        button.setMargin(new Insets(9, 14, 9, 14));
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
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        return table;
    }

    static JScrollPane scroll(JTable table) { return new JScrollPane(table); }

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

    static void styleDefaults() {
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
    }

    static void setHeader(JPanel parent, String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(3, 3));
        header.setOpaque(false);
        javax.swing.JLabel heading = new javax.swing.JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 21f));
        heading.setForeground(NAVY);
        javax.swing.JLabel subheading = new javax.swing.JLabel(subtitle);
        subheading.setForeground(new Color(102, 113, 127));
        header.add(heading, BorderLayout.NORTH);
        header.add(subheading, BorderLayout.SOUTH);
        parent.add(header, BorderLayout.NORTH);
    }

    static JTextField field(int columns) { return new JTextField(columns); }
}
