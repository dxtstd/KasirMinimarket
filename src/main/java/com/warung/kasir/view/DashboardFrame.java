package com.warung.kasir.view;

import com.warung.kasir.dao.BarangDAO;
import com.warung.kasir.dao.PenjualanDAO;
import com.warung.kasir.model.User;
import com.warung.kasir.util.RupiahUtil;
import com.warung.kasir.util.Session;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardFrame extends JFrame {
    private final PenjualanDAO salesDAO = new PenjualanDAO();
    private final BarangDAO itemDAO = new BarangDAO();

    public DashboardFrame() {
        Ui.prepareFrame(this, "Dashboard Kasir Warung");
        User user = Session.getCurrentUser();
        JPanel page = Ui.page();
        Ui.setHeader(page, "Dashboard", Ui.STUDENT + "   |   "
                + user.getNama() + " (" + user.getRole() + ")");

        JPanel body = new JPanel(new BorderLayout(12, 16));
        body.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 12));
        metrics.setOpaque(false);
        JLabel transactions = metric("Transaksi Hari Ini", "...");
        JLabel revenue = metric("Omzet Hari Ini", "...");
        JLabel products = metric("Jenis Barang", "...");
        JLabel lowStock = metric("Stok Menipis (<= 5)", "...");
        metrics.add(transactions);
        metrics.add(revenue);
        metrics.add(products);
        metrics.add(lowStock);
        body.add(metrics, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(0, 3, 12, 12));
        menu.setOpaque(false);
        addMenu(menu, "Transaksi Kasir", () -> new TransaksiKasirFrame().setVisible(true));
        addMenu(menu, "Riwayat Transaksi", () -> new RiwayatTransaksiFrame().setVisible(true));
        if (Session.isAdmin()) {
            addMenu(menu, "Master Barang & Kategori", () -> new MasterBarangFrame().setVisible(true));
            addMenu(menu, "Manajemen User", () -> new ManajemenUserFrame().setVisible(true));
            addMenu(menu, "Laporan", () -> new LaporanFrame().setVisible(true));
        } else {
            addMenu(menu, "Laporan", () -> new LaporanFrame().setVisible(true));
        }
        addMenu(menu, "Keluar", this::logout);
        body.add(menu, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);

        JButton refreshButton = Ui.button("Perbarui Ringkasan");
        refreshButton.addActionListener(event -> loadSummary(transactions, revenue, products, lowStock));
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.add(refreshButton, BorderLayout.EAST);
        page.add(footer, BorderLayout.SOUTH);
        add(page);
        setSize(920, 580);
        setLocationRelativeTo(null);
        loadSummary(transactions, revenue, products, lowStock);
    }

    private JLabel metric(String title, String value) {
        JLabel label = new JLabel("<html><div style='padding:14px'><span style='color:#66717f'>"
                + title + "</span><br><b style='font-size:20px'>" + value + "</b></div></html>");
        label.setOpaque(true);
        label.setBackground(java.awt.Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(new java.awt.Color(224, 230, 237)));
        return label;
    }

    private void loadSummary(JLabel transactions, JLabel revenue, JLabel products, JLabel lowStock) {
        try {
            int[] summary = salesDAO.getTodaySummary();
            transactions.setText(metricText("Transaksi Hari Ini", String.valueOf(summary[0])));
            revenue.setText(metricText("Omzet Hari Ini", RupiahUtil.format(summary[1])));
            products.setText(metricText("Jenis Barang", String.valueOf(itemDAO.findAll("").size())));
            lowStock.setText(metricText("Stok Menipis (<= 5)", String.valueOf(summary[2])));
        } catch (Exception exception) {
            Ui.error(this, exception);
        }
    }

    private String metricText(String title, String value) {
        return "<html><div style='padding:14px'><span style='color:#66717f'>" + title
                + "</span><br><b style='font-size:20px'>" + value + "</b></div></html>";
    }

    private void addMenu(JPanel panel, String text, Runnable action) {
        JButton button = Ui.button(text);
        button.setBackground(java.awt.Color.WHITE);
        button.addActionListener(event -> action.run());
        panel.add(button);
    }

    private void logout() {
        Session.end();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
