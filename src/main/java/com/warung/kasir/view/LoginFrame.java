package com.warung.kasir.view;

import com.warung.kasir.dao.UserDAO;
import com.warung.kasir.model.User;
import com.warung.kasir.util.Session;
import java.awt.BorderLayout;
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
        Ui.prepareFrame(this, "Kasir Warung");
        JPanel page = Ui.page();
        JPanel card = new JPanel(new BorderLayout(12, 18));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(224, 230, 237)),
                BorderFactory.createEmptyBorder(28, 30, 28, 30)));
        JPanel fields = new JPanel(new GridLayout(2, 2, 10, 12));
        fields.add(new JLabel("Username"));
        fields.add(usernameField);
        fields.add(new JLabel("Password"));
        fields.add(passwordField);

        JLabel heading = new JLabel("<html><b>Masuk ke Kasir Warung</b><br><span style='font-size:11px'>"
                + Ui.STUDENT + "</span></html>");
        heading.setFont(heading.getFont().deriveFont(20f));
        JButton loginButton = Ui.button("Masuk");
        loginButton.addActionListener(event -> login());
        passwordField.addActionListener(event -> login());
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(loginButton, BorderLayout.EAST);

        card.add(heading, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(footer, BorderLayout.SOUTH);
        page.add(card, BorderLayout.CENTER);
        add(page);
        setSize(440, 300);
        setLocationRelativeTo(null);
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
