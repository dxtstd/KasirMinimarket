package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.PenjualanDAO;
import com.minimarket.kasir.util.RupiahUtil;
import com.minimarket.kasir.util.Session;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.awt.print.PrinterException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class LaporanFrame extends JFrame {
    private final PenjualanDAO salesDAO = new PenjualanDAO();
    private final JTextField fromField = Ui.field(10);
    private final JTextField toField = Ui.field(10);
    private final DefaultTableModel salesModel = Ui.tableModel("Ringkasan", "Nilai");
    private final DefaultTableModel bestModel = Ui.tableModel("Kode Barang", "Nama Barang", "Qty Terjual", "Omzet");
    private final DefaultTableModel stockModel = Ui.tableModel("Kode", "Nama Barang", "Satuan", "Stok", "Harga Jual");
    private final DefaultTableModel profitModel = Ui.tableModel("Kode Barang", "Nama Barang", "Qty Terjual", "Laba Kotor");
    private final JTable salesTable = Ui.table(salesModel);
    private final JTable bestTable = Ui.table(bestModel);
    private final JTable stockTable = Ui.table(stockModel);
    private final JTable profitTable = Ui.table(profitModel);

    public LaporanFrame() {
        Ui.prepareFrame(this, "Laporan");
        JPanel page = Ui.page();
        JPanel headerArea = new JPanel(new BorderLayout(8, 8));
        headerArea.setOpaque(false);
        Ui.setHeader(headerArea, "Laporan", "Ringkasan penjualan, barang terlaris, stok, dan laba kotor.");
        fromField.setText(LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE));
        toField.setText(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
        JPanel filter = Ui.cardPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filter.add(new JLabel("Periode dari"));
        filter.add(fromField);
        filter.add(new JLabel("sampai"));
        filter.add(toField);
        JButton refresh = Ui.primaryButton("Tampilkan laporan");
        refresh.addActionListener(event -> loadAll());
        filter.add(refresh);
        headerArea.add(filter, BorderLayout.SOUTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Penjualan Periode", reportPanel(salesTable));
        tabs.addTab("Barang Terlaris", reportPanel(bestTable));
        tabs.addTab("Stok Barang", reportPanel(stockTable));
        if (Session.isAdmin()) tabs.addTab("Laba Kotor", reportPanel(profitTable));
        page.add(headerArea, BorderLayout.NORTH);
        page.add(tabs, BorderLayout.CENTER);
        add(page);
        setSize(960, 600);
        setLocationRelativeTo(null);
        loadAll();
    }

    private JPanel reportPanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(false);
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 4, 4, 4));
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.setOpaque(false);
        JButton print = Ui.button("Cetak Tabel");
        print.addActionListener(event -> printTable(table));
        controls.add(print);
        panel.add(controls, BorderLayout.NORTH);
        panel.add(Ui.scroll(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadAll() {
        try {
            LocalDate from = LocalDate.parse(fromField.getText().trim());
            LocalDate to = LocalDate.parse(toField.getText().trim());
            if (to.isBefore(from)) throw new IllegalArgumentException("Tanggal sampai tidak boleh sebelum tanggal dari.");
            salesModel.setRowCount(0);
            for (Object[] row : salesDAO.salesReport(from, to)) {
                Object value = row[0].equals("Jumlah transaksi")
                        ? row[1] : RupiahUtil.format(((Number) row[1]).longValue());
                salesModel.addRow(new Object[]{row[0], value});
            }
            fillReport(bestModel, salesDAO.bestSellingReport(from, to), new int[]{3});
            if (Session.isAdmin()) fillReport(profitModel, salesDAO.grossProfitReport(from, to), new int[]{3});
            loadStock();
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void loadStock() {
        try {
            stockModel.setRowCount(0);
            for (Object[] row : salesDAO.stockReport()) {
                stockModel.addRow(new Object[]{row[0], row[1], row[2],
                    (int) row[3] <= 5 ? "<html><b style='color:#c0392b'>" + row[3] + "</b></html>" : row[3],
                    RupiahUtil.format(((Number) row[4]).longValue())});
            }
        } catch (Exception exception) { Ui.error(this, exception); }
    }

    private void fillReport(DefaultTableModel model, java.util.List<Object[]> rows, int[] currencyColumns) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            Object[] formatted = row.clone();
            for (int column : currencyColumns) {
                if (formatted[column] != null) {
                    formatted[column] = RupiahUtil.format(((Number) formatted[column]).longValue());
                }
            }
            model.addRow(formatted);
        }
    }

    private void printTable(JTable table) {
        try { table.print(); }
        catch (PrinterException exception) { Ui.error(this, exception); }
    }
}
