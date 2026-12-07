package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.UserDAO;
import com.minimarket.kasir.model.User;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class ManajemenUserFrame extends JFrame {
    private final UserDAO userDAO = new UserDAO();
    private final JTextField nameField = Ui.field(16);
    private final JTextField usernameField = Ui.field(14);
    private final JPasswordField passwordField = new JPasswordField(14);
    private final JComboBox<String> roleBox = new JComboBox<>(new String[]{"kasir", "admin"});
    private final DefaultTableModel model = Ui.tableModel("ID", "Nama", "Username", "Role", "Aktif");
    private final JTable table = Ui.table(model);
    private int selectedId;
    private boolean selectedActive;

    public ManajemenUserFrame() {
        Ui.prepareFrame(this, "Manajemen User");
        JPanel page = Ui.page();
        Ui.setHeader(page, "Manajemen User", "Tambah akun, ubah data, dan atur status pengguna.");
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);
        JPanel form = Ui.cardPanel(new GridLayout(2, 4, 10, 10));
        form.add(fieldPanel("Nama", nameField));
        form.add(fieldPanel("Username", usernameField));
        form.add(fieldPanel("Password (kosong saat edit)", passwordField));
        form.add(fieldPanel("Role", roleBox));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.setOpaque(false);
        JButton save = Ui.primaryButton("Simpan pengguna");
        save.addActionListener(event -> save());
        JButton active = Ui.button("Aktif/Nonaktif");
        active.addActionListener(event -> toggleActive());
        JButton resetPassword = Ui.button("Reset Password");
        resetPassword.addActionListener(event -> resetPassword());
        JButton clear = Ui.button("Baru");
        clear.addActionListener(event -> clearForm());
        buttons.add(save);
        buttons.add(active);
        buttons.add(resetPassword);
        buttons.add(clear);
        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        top.add(buttons, BorderLayout.SOUTH);
        table.getSelectionModel().addListSelectionListener(this::selectUser);
        content.add(top, BorderLayout.NORTH);
        content.add(Ui.scroll(table), BorderLayout.CENTER);
        page.add(content, BorderLayout.CENTER);
        add(page);
        setSize(850, 560);
        setLocationRelativeTo(null);
        loadUsers();
    }

    private JPanel fieldPanel(String label, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        panel.add(Ui.sectionLabel(label), BorderLayout.NORTH);
        if (field instanceof JTextField textField) Ui.styleInput(textField);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void loadUsers() {
        try {
            model.setRowCount(0);
            List<User> users = userDAO.findAll();
            for (User user : users) {
                model.addRow(new Object[]{user.getId(), user.getNama(), user.getUsername(),
                    user.getRole(), user.isAktif() ? "Aktif" : "Nonaktif"});
            }
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void selectUser(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || table.getSelectedRow() < 0) return;
        int row = table.convertRowIndexToModel(table.getSelectedRow());
        selectedId = (int) model.getValueAt(row, 0);
        selectedActive = "Aktif".equals(model.getValueAt(row, 4));
        nameField.setText(String.valueOf(model.getValueAt(row, 1)));
        usernameField.setText(String.valueOf(model.getValueAt(row, 2)));
        roleBox.setSelectedItem(model.getValueAt(row, 3));
        passwordField.setText("");
    }

    private void save() {
        try {
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            if (name.isEmpty() || username.isEmpty() || (selectedId == 0 && password.isEmpty())) {
                Ui.info(this, "Nama, username, dan password untuk user baru wajib diisi.");
                return;
            }
            userDAO.save(selectedId, name, username, (String) roleBox.getSelectedItem(), password);
            clearForm();
            loadUsers();
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void toggleActive() {
        if (selectedId == 0) { Ui.info(this, "Pilih user terlebih dahulu."); return; }
        try {
            userDAO.setActive(selectedId, !selectedActive);
            loadUsers();
            clearForm();
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void resetPassword() {
        if (selectedId == 0) { Ui.info(this, "Pilih user terlebih dahulu."); return; }
        String password = javax.swing.JOptionPane.showInputDialog(this,
                "Password baru:", Ui.title("Reset Password"), javax.swing.JOptionPane.QUESTION_MESSAGE);
        if (password == null || password.isBlank()) return;
        try {
            userDAO.resetPassword(selectedId, password);
            Ui.info(this, "Password berhasil diperbarui.");
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void clearForm() {
        selectedId = 0;
        nameField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        roleBox.setSelectedItem("kasir");
        table.clearSelection();
    }
}
