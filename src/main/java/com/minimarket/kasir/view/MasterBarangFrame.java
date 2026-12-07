package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.BarangDAO;
import com.minimarket.kasir.dao.KategoriDAO;
import com.minimarket.kasir.model.Barang;
import com.minimarket.kasir.model.Kategori;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.BorderFactory;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class MasterBarangFrame extends JFrame {
    private final BarangDAO itemDAO = new BarangDAO();
    private final KategoriDAO categoryDAO = new KategoriDAO();
    private final JTextField codeField = Ui.field(12);
    private final JTextField nameField = Ui.field(18);
    private final JComboBox<Kategori> categoryBox = new JComboBox<>();
    private final JTextField unitField = Ui.field(8);
    private final JTextField buyField = Ui.field(10);
    private final JTextField sellField = Ui.field(10);
    private final JTextField stockField = Ui.field(8);
    private final JTextField searchField = Ui.field(16);
    private final DefaultTableModel itemModel = Ui.tableModel("ID", "Kode", "Nama Barang",
            "Kategori", "Satuan", "Harga Beli", "Harga Jual", "Stok");
    private final JTable itemTable = Ui.table(itemModel);
    private final DefaultTableModel categoryModel = Ui.tableModel("ID", "Nama Kategori");
    private int selectedId;

    public MasterBarangFrame() {
        Ui.prepareFrame(this, "Master Barang dan Kategori");
        categoryBox.setBorder(BorderFactory.createLineBorder(Ui.BORDER));
        JPanel page = Ui.page();
        Ui.setHeader(page, "Master Barang & Kategori", "Kelola persediaan dan kategori barang.");
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        tabs.addTab("Barang", createItemsTab());
        tabs.addTab("Kategori", createCategoriesTab());
        page.add(tabs, BorderLayout.CENTER);
        add(page);
        setSize(1050, 650);
        setLocationRelativeTo(null);
        loadItems();
        loadCategories();
    }

    private JPanel createItemsTab() {
        JPanel tab = new JPanel(new BorderLayout(10, 10));
        tab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 4, 4, 4));
        JPanel form = Ui.cardPanel(new GridLayout(2, 4, 10, 10));
        form.add(fieldPanel("Kode barang", codeField));
        form.add(fieldPanel("Nama barang", nameField));
        form.add(fieldPanel("Kategori", categoryBox));
        form.add(fieldPanel("Satuan", unitField));
        form.add(fieldPanel("Harga beli", buyField));
        form.add(fieldPanel("Harga jual", sellField));
        form.add(fieldPanel("Stok", stockField));
        JButton save = Ui.primaryButton("Simpan barang");
        save.addActionListener(event -> saveItem());
        form.add(save);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(form, BorderLayout.NORTH);
        JPanel search = Ui.cardPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        search.add(new JLabel("Cari kode/nama"));
        search.add(searchField);
        JButton find = Ui.button("Cari");
        find.addActionListener(event -> loadItems());
        JButton reset = Ui.button("Baru");
        reset.addActionListener(event -> clearForm());
        search.add(find);
        search.add(reset);
        top.add(search, BorderLayout.SOUTH);
        itemTable.getSelectionModel().addListSelectionListener(this::selectItem);
        tab.add(top, BorderLayout.NORTH);
        tab.add(Ui.scroll(itemTable), BorderLayout.CENTER);
        return tab;
    }

    private JPanel createCategoriesTab() {
        JPanel tab = new JPanel(new BorderLayout(10, 10));
        tab.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 4, 4, 4));
        JTable categoryTable = Ui.table(categoryModel);
        JTextField categoryName = Ui.field(25);
        JPanel add = Ui.cardPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        add.add(new JLabel("Nama kategori"));
        add.add(categoryName);
        JButton addButton = Ui.primaryButton("Tambah kategori");
        addButton.addActionListener(event -> {
            String name = categoryName.getText().trim();
            if (name.isEmpty()) {
                Ui.info(this, "Nama kategori wajib diisi.");
                return;
            }
            try {
                categoryDAO.add(name);
                categoryName.setText("");
                loadCategories();
            } catch (Exception exception) { Ui.error(this, exception); }
        });
        add.add(addButton);
        tab.add(add, BorderLayout.NORTH);
        tab.add(Ui.scroll(categoryTable), BorderLayout.CENTER);
        return tab;
    }

    private JPanel fieldPanel(String label, java.awt.Component field) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        panel.add(Ui.sectionLabel(label), BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private void loadItems() {
        try {
            itemModel.setRowCount(0);
            for (Barang item : itemDAO.findAll(searchField.getText().trim())) {
                itemModel.addRow(new Object[]{item.getId(), item.getKode(), item.getNama(),
                    item.getKategori(), item.getSatuan(), item.getHargaBeli(), item.getHargaJual(), item.getStok()});
            }
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void loadCategories() {
        try {
            List<Kategori> categories = categoryDAO.findAll();
            categoryBox.removeAllItems();
            categoryModel.setRowCount(0);
            for (Kategori category : categories) {
                categoryBox.addItem(category);
                categoryModel.addRow(new Object[]{category.getId(), category.getNama()});
            }
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void selectItem(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || itemTable.getSelectedRow() < 0) return;
        int row = itemTable.convertRowIndexToModel(itemTable.getSelectedRow());
        selectedId = (int) itemModel.getValueAt(row, 0);
        codeField.setText(String.valueOf(itemModel.getValueAt(row, 1)));
        nameField.setText(String.valueOf(itemModel.getValueAt(row, 2)));
        unitField.setText(String.valueOf(itemModel.getValueAt(row, 4)));
        buyField.setText(String.valueOf(itemModel.getValueAt(row, 5)));
        sellField.setText(String.valueOf(itemModel.getValueAt(row, 6)));
        stockField.setText(String.valueOf(itemModel.getValueAt(row, 7)));
        try {
            Barang item = itemDAO.findByCode(codeField.getText());
            if (item != null) {
                for (int i = 0; i < categoryBox.getItemCount(); i++) {
                    if (categoryBox.getItemAt(i).getId() == item.getIdKategori()) categoryBox.setSelectedIndex(i);
                }
            }
        } catch (SQLException exception) { Ui.error(this, exception); }
    }

    private void saveItem() {
        try {
            if (codeField.getText().isBlank() || nameField.getText().isBlank()
                    || unitField.getText().isBlank() || categoryBox.getSelectedItem() == null) {
                throw new IllegalArgumentException("Lengkapi kode, nama, kategori, dan satuan barang.");
            }
            int buy = parseNumber(buyField.getText(), "Harga beli");
            int sell = parseNumber(sellField.getText(), "Harga jual");
            int stock = parseNumber(stockField.getText(), "Stok");
            if (buy < 0 || sell < buy) throw new IllegalArgumentException("Harga jual harus >= harga beli.");
            if (stock < 0) throw new IllegalArgumentException("Stok tidak boleh negatif.");
            Kategori category = (Kategori) categoryBox.getSelectedItem();
            itemDAO.save(selectedId, codeField.getText().trim(), nameField.getText().trim(),
                    category.getId(), unitField.getText().trim(), buy, sell, stock);
            clearForm();
            loadItems();
        } catch (NumberFormatException exception) {
            Ui.info(this, "Harga dan stok harus berupa angka bulat.");
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private int parseNumber(String text, String label) {
        try { return Integer.parseInt(text.trim()); }
        catch (NumberFormatException exception) { throw new NumberFormatException(label); }
    }

    private void clearForm() {
        selectedId = 0;
        itemTable.clearSelection();
        codeField.setText("");
        nameField.setText("");
        unitField.setText("");
        buyField.setText("");
        sellField.setText("");
        stockField.setText("");
    }
}
