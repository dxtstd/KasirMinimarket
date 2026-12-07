package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.UserDAO;
import com.minimarket.kasir.model.User;
import com.minimarket.kasir.util.Session;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends JFrame {
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        Ui.prepareFrame(this, "Kasir Minimarket");
        JPanel page = Ui.page();
        JPanel card = Ui.cardPanel(new BorderLayout(0, 0));
        JPanel brand = new JPanel(new BorderLayout(4, 8));
        brand.setBackground(Ui.NAVY);
        brand.setBorder(BorderFactory.createEmptyBorder(28, 24, 28, 24));
        JLabel brandName = new JLabel("<html><b>MINIMARKET<br>KASIR</b></html>");
        brandName.setFont(brandName.getFont().deriveFont(24f));
        brandName.setForeground(Color.WHITE);
        JLabel identity = new JLabel("<html><span style='color:#d8e2ec'>"
                + Ui.STUDENT + "</span><br><span style='color:#d8e2ec'>Aplikasi Point of Sale</span></html>");
        identity.setForeground(Color.WHITE);
        brand.add(brandName, BorderLayout.NORTH);
        brand.add(identity, BorderLayout.SOUTH);

        JPanel form = new JPanel(new BorderLayout(8, 16));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(26, 28, 24, 24));
        JLabel heading = new JLabel("Selamat datang");
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 21f));
        heading.setForeground(Ui.NAVY);
        JLabel subtitle = new JLabel("Masuk untuk melanjutkan ke kasir.");
        subtitle.setForeground(Ui.MUTED);
        JPanel title = new JPanel(new GridLayout(2, 1, 2, 2));
        title.setOpaque(false);
        title.add(heading);
        title.add(subtitle);

        JPanel fields = new JPanel(new GridLayout(2, 1, 0, 12));
        fields.setOpaque(false);
        fields.add(fieldPanel("Username", usernameField));
        fields.add(fieldPanel("Password", passwordField));
        JButton loginButton = Ui.primaryButton("Masuk");
        loginButton.addActionListener(event -> login());
        passwordField.addActionListener(event -> login());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(loginButton);

        form.add(title, BorderLayout.NORTH);
        form.add(fields, BorderLayout.CENTER);
        form.add(footer, BorderLayout.SOUTH);
        card.add(brand, BorderLayout.WEST);
        card.add(form, BorderLayout.CENTER);
        page.add(card, BorderLayout.CENTER);
        add(page);
        setSize(650, 380);
        setMinimumSize(new java.awt.Dimension(600, 350));
        setLocationRelativeTo(null);
    }

    private JPanel fieldPanel(String label, javax.swing.JTextField field) {
        Ui.styleInput(field);
        JPanel panel = new JPanel(new BorderLayout(4, 6));
        panel.setOpaque(false);
        panel.add(Ui.sectionLabel(label), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void login() {
        try {
            User user = userDAO.login(usernameField.getText().trim(),
                    new String(passwordField.getPassword()));
            if (user == null) {
                JOptionPane.showMessageDialog(this, "Username atau password salah, atau akun tidak aktif.",
                        Ui.title("Login Gagal"), JOptionPane.WARNING_MESSAGE);
                return;
            }
            Session.start(user);
            new DashboardFrame().setVisible(true);
            dispose();
        } catch (Exception exception) {
            Ui.error(this, exception);
        }
    }
}
