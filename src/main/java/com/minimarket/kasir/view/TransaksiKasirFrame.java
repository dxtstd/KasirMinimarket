package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.BarangDAO;
import com.minimarket.kasir.dao.PenjualanDAO;
import com.minimarket.kasir.model.Barang;
import com.minimarket.kasir.model.Penjualan;
import com.minimarket.kasir.util.RupiahUtil;
import com.minimarket.kasir.util.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

public class TransaksiKasirFrame extends JFrame {
    private final BarangDAO itemDAO = new BarangDAO();
    private final PenjualanDAO salesDAO = new PenjualanDAO();
    private final List<CartEntry> cart = new ArrayList<>();
    private final JTextField invoiceField = Ui.field(14);
    private final JTextField codeField = Ui.field(12);
    private final JTextField discountField = Ui.field(10);
    private final JTextField paidField = Ui.field(12);
    private final JLabel totalLabel = new JLabel();
    private final JLabel grandTotalLabel = new JLabel();
    private final JLabel changeLabel = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Kode", "Nama Barang", "Harga", "Qty", "Subtotal", "Stok"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return column == 3; }
        @Override
        public void setValueAt(Object value, int row, int column) {
            if (column == 3) {
                try {
                    int qty = Integer.parseInt(value.toString());
                    CartEntry entry = cart.get(row);
                    if (qty < 1 || qty > entry.item.getStok()) {
                        Ui.info(TransaksiKasirFrame.this, "Qty harus antara 1 dan stok tersedia.");
                        return;
                    }
                    entry.qty = qty;
                    super.setValueAt(qty, row, column);
                    super.setValueAt(entry.item.getHargaJual() * qty, row, 4);
                    updateTotals();
                } catch (NumberFormatException exception) {
                    Ui.info(TransaksiKasirFrame.this, "Qty harus berupa angka bulat.");
                }
                return;
            }
            super.setValueAt(value, row, column);
        }
    };
    private final JTable table = Ui.table(model);

    public TransaksiKasirFrame() {
        Ui.prepareFrame(this, "Transaksi Kasir");
        JPanel page = Ui.page();
        Ui.setHeader(page, "Transaksi Penjualan", "Masukkan kode barang atau pilih dari daftar stok.");
        invoiceField.setEditable(false);
        JPanel entry = Ui.cardPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        entry.add(new JLabel("No. Faktur"));
        entry.add(invoiceField);
        entry.add(new JLabel("Kode Barang"));
        entry.add(codeField);
        JButton addItem = Ui.button("Tambah");
        addItem.addActionListener(event -> addByCode());
        codeField.addActionListener(event -> addByCode());
        entry.add(addItem);
        JButton picker = Ui.button("Pilih Barang");
        picker.addActionListener(event -> chooseItem());
        entry.add(picker);

        JPanel totals = Ui.cardPanel(new GridLayout(2, 3, 12, 10));
        totals.add(labelField("Diskon (nominal atau %)", discountField));
        totals.add(labelField("Bayar", paidField));
        totals.add(labelField("Total", totalLabel));
        totals.add(labelField("Tagihan", grandTotalLabel));
        totals.add(labelField("Kembalian", changeLabel));
        JButton save = Ui.primaryButton("Simpan transaksi");
        save.addActionListener(event -> saveSale());
        totals.add(save);
        DocumentListener totalsListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent event) { updateTotals(); }
            @Override
            public void removeUpdate(DocumentEvent event) { updateTotals(); }
            @Override
            public void changedUpdate(DocumentEvent event) { updateTotals(); }
        };
        discountField.getDocument().addDocumentListener(totalsListener);
        paidField.getDocument().addDocumentListener(totalsListener);

        JPanel top = new JPanel(new BorderLayout(8, 8));
        top.setOpaque(false);
        top.add(entry, BorderLayout.NORTH);
        top.add(totals, BorderLayout.SOUTH);
        JPanel lower = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lower.setOpaque(false);
        JButton remove = Ui.button("Hapus Item Terpilih");
        remove.addActionListener(event -> removeSelected());
        JButton reset = Ui.button("Kosongkan Transaksi");
        reset.addActionListener(event -> resetCart());
        lower.add(remove);
        lower.add(reset);
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(Ui.scroll(table), BorderLayout.CENTER);
        center.add(lower, BorderLayout.SOUTH);
        page.add(top, BorderLayout.NORTH);
        page.add(center, BorderLayout.CENTER);
        add(page);
        setSize(1000, 620);
        setLocationRelativeTo(null);
        updateInvoice();
        updateTotals();
    }

    private JPanel labelField(String label, java.awt.Component component) {
        JPanel panel = new JPanel(new BorderLayout(4, 4));
        panel.setOpaque(false);
        panel.add(Ui.sectionLabel(label), BorderLayout.NORTH);
        if (component instanceof JLabel value) {
            value.setFont(value.getFont().deriveFont(java.awt.Font.BOLD, 15f));
            value.setForeground(Ui.NAVY);
        }
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private void updateInvoice() {
        try { invoiceField.setText(salesDAO.nextInvoiceNumber()); }
        catch (Exception exception) { Ui.error(this, exception); }
    }

    private void addByCode() {
        String code = codeField.getText().trim();
        if (code.isEmpty()) return;
        try {
            Barang item = itemDAO.findByCode(code);
            if (item == null || item.getStok() <= 0) {
                Ui.info(this, "Barang tidak ditemukan atau stok habis.");
                return;
            }
            addItem(item);
            codeField.setText("");
            codeField.requestFocusInWindow();
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void chooseItem() {
        try {
            List<Barang> items = itemDAO.findInStock();
            if (items.isEmpty()) { Ui.info(this, "Tidak ada barang yang tersedia."); return; }
            Object selected = JOptionPane.showInputDialog(this, "Pilih barang:", Ui.title("Daftar Barang"),
                    JOptionPane.PLAIN_MESSAGE, null, items.toArray(), items.get(0));
            if (selected instanceof Barang item) addItem(item);
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void addItem(Barang item) {
        for (CartEntry entry : cart) {
            if (entry.item.getId() == item.getId()) {
                if (entry.qty >= item.getStok()) {
                    Ui.info(this, "Qty sudah mencapai stok yang tersedia.");
                    return;
                }
                entry.qty++;
                refreshCart();
                return;
            }
        }
        cart.add(new CartEntry(item));
        refreshCart();
    }

    private void refreshCart() {
        model.setRowCount(0);
        for (CartEntry entry : cart) {
            model.addRow(new Object[]{entry.item.getKode(), entry.item.getNama(),
                entry.item.getHargaJual(), entry.qty, entry.item.getHargaJual() * entry.qty,
                entry.item.getStok()});
        }
        updateTotals();
    }

    private void removeSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { Ui.info(this, "Pilih barang yang akan dihapus."); return; }
        cart.remove(table.convertRowIndexToModel(row));
        refreshCart();
    }

    private int total() {
        int total = 0;
        for (CartEntry entry : cart) total = Math.addExact(total,
                Math.multiplyExact(entry.item.getHargaJual(), entry.qty));
        return total;
    }

    private int discount(int total) {
        String value = discountField.getText().trim();
        if (value.isEmpty()) return 0;
        if (value.endsWith("%")) {
            double percent = Double.parseDouble(value.substring(0, value.length() - 1).trim());
            if (percent < 0 || percent > 100) throw new IllegalArgumentException("Diskon persen harus 0-100%.");
            return (int) Math.round(total * percent / 100.0);
        }
        int amount = Integer.parseInt(value);
        if (amount < 0 || amount > total) throw new IllegalArgumentException("Diskon harus antara 0 dan total.");
        return amount;
    }

    private void updateTotals() {
        try {
            int total = total();
            int discount = discount(total);
            int payable = total - discount;
            int paid = paidField.getText().isBlank() ? 0 : Integer.parseInt(paidField.getText().trim());
            totalLabel.setText(RupiahUtil.format(total));
            grandTotalLabel.setText(RupiahUtil.format(payable));
            changeLabel.setText(RupiahUtil.format(Math.max(0, paid - payable)));
        } catch (IllegalArgumentException exception) {
            totalLabel.setText(RupiahUtil.format(total()));
            grandTotalLabel.setText("-");
            changeLabel.setText("-");
        }
    }

    private void saveSale() {
        if (table.isEditing()) table.getCellEditor().stopCellEditing();
        if (cart.isEmpty()) { Ui.info(this, "Keranjang masih kosong."); return; }
        try {
            int total = total();
            int discount = discount(total);
            int paid = Integer.parseInt(paidField.getText().trim());
            if (paid < total - discount) {
                Ui.info(this, "Jumlah bayar kurang dari total tagihan.");
                return;
            }
            List<Barang> items = new ArrayList<>();
            List<Integer> quantities = new ArrayList<>();
            for (CartEntry entry : cart) {
                items.add(entry.item);
                quantities.add(entry.qty);
            }
            String invoice = invoiceField.getText();
            salesDAO.save(invoice, Session.getCurrentUser().getId(), items, quantities, total, discount, paid);
            Penjualan saved = salesDAO.findByInvoice(invoice);
            resetCart();
            updateInvoice();
            new StrukDialog(this, saved).setVisible(true);
        } catch (NumberFormatException exception) {
            Ui.info(this, "Bayar harus diisi dengan angka bulat.");
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void resetCart() {
        cart.clear();
        model.setRowCount(0);
        discountField.setText("");
        paidField.setText("");
        updateTotals();
    }

    private static class CartEntry {
        private final Barang item;
        private int qty = 1;
        private CartEntry(Barang item) { this.item = item; }
    }
}
