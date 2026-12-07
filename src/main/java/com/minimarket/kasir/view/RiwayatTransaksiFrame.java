package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.PenjualanDAO;
import com.minimarket.kasir.model.DetailPenjualan;
import com.minimarket.kasir.model.Penjualan;
import com.minimarket.kasir.util.RupiahUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

public class RiwayatTransaksiFrame extends JFrame {
    private final PenjualanDAO salesDAO = new PenjualanDAO();
    private final JTextField fromField = Ui.field(10);
    private final JTextField toField = Ui.field(10);
    private final DefaultTableModel salesModel = Ui.tableModel("No. Faktur", "Tanggal", "Kasir",
            "Total", "Diskon", "Bayar", "Kembalian");
    private final JTable salesTable = Ui.table(salesModel);
    private final DefaultTableModel detailModel = Ui.tableModel("Nama Barang", "Harga", "Qty", "Subtotal");
    private final JTable detailTable = Ui.table(detailModel);
    private String selectedInvoice;

    public RiwayatTransaksiFrame() {
        Ui.prepareFrame(this, "Riwayat Transaksi");
        JPanel page = Ui.page();
        Ui.setHeader(page, "Riwayat Transaksi", "Cari transaksi berdasarkan tanggal dan cetak ulang struk.");
        fromField.setText(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        toField.setText(fromField.getText());
        JPanel filter = Ui.cardPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.add(new JLabel("Dari (yyyy-mm-dd)"));
        filter.add(fromField);
        filter.add(new JLabel("Sampai"));
        filter.add(toField);
        JButton search = Ui.primaryButton("Tampilkan");
        search.addActionListener(event -> loadSales());
        filter.add(search);
        JButton print = Ui.button("Cetak Ulang Struk");
        print.addActionListener(event -> printReceipt());
        filter.add(print);
        salesTable.getSelectionModel().addListSelectionListener(this::selectSale);
        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setOpaque(false);
        content.add(Ui.scroll(salesTable), BorderLayout.CENTER);
        JPanel detail = Ui.cardPanel(new BorderLayout(8, 8));
        detail.add(Ui.sectionLabel("DETAIL BARANG"), BorderLayout.NORTH);
        detail.add(Ui.scroll(detailTable), BorderLayout.CENTER);
        detail.setPreferredSize(new java.awt.Dimension(300, 180));
        content.add(detail, BorderLayout.SOUTH);
        page.add(filter, BorderLayout.NORTH);
        page.add(content, BorderLayout.CENTER);
        add(page);
        setSize(1050, 680);
        setLocationRelativeTo(null);
        loadSales();
    }

    private void loadSales() {
        try {
            LocalDate from = LocalDate.parse(fromField.getText().trim());
            LocalDate to = LocalDate.parse(toField.getText().trim());
            if (to.isBefore(from)) throw new IllegalArgumentException("Tanggal sampai tidak boleh sebelum tanggal dari.");
            salesModel.setRowCount(0);
            detailModel.setRowCount(0);
            for (Penjualan sale : salesDAO.findSales(from, to)) {
                salesModel.addRow(new Object[]{sale.getNoFaktur(),
                    sale.getTanggal().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")),
                    sale.getNamaKasir(), RupiahUtil.format(sale.getTotal()), RupiahUtil.format(sale.getDiskon()),
                    RupiahUtil.format(sale.getBayar()), RupiahUtil.format(sale.getKembalian())});
            }
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void selectSale(ListSelectionEvent event) {
        if (event.getValueIsAdjusting() || salesTable.getSelectedRow() < 0) return;
        int row = salesTable.convertRowIndexToModel(salesTable.getSelectedRow());
        selectedInvoice = String.valueOf(salesModel.getValueAt(row, 0));
        try {
            Penjualan sale = salesDAO.findByInvoice(selectedInvoice);
            detailModel.setRowCount(0);
            if (sale != null) {
                for (DetailPenjualan item : sale.getDetail()) {
                    detailModel.addRow(new Object[]{item.getNamaBarang(), RupiahUtil.format(item.getHarga()),
                        item.getQty(), RupiahUtil.format(item.getSubtotal())});
                }
            }
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void printReceipt() {
        if (selectedInvoice == null) { Ui.info(this, "Pilih transaksi terlebih dahulu."); return; }
        try {
            Penjualan sale = salesDAO.findByInvoice(selectedInvoice);
            if (sale != null) new StrukDialog(this, sale).setVisible(true);
        } catch (Exception exception) { Ui.error(this, exception); }
    }
}
