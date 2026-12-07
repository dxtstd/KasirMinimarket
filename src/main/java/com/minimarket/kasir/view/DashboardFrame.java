package com.minimarket.kasir.view;

import com.minimarket.kasir.dao.BarangDAO;
import com.minimarket.kasir.dao.PenjualanDAO;
import com.minimarket.kasir.model.User;
import com.minimarket.kasir.util.RupiahUtil;
import com.minimarket.kasir.util.Session;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class DashboardFrame extends JFrame {
    private final PenjualanDAO salesDAO = new PenjualanDAO();
    private final BarangDAO itemDAO = new BarangDAO();
    private final JLabel transactionsValue = new JLabel("—");
    private final JLabel revenueValue = new JLabel("—");
    private final JLabel productsValue = new JLabel("—");
    private final JLabel lowStockValue = new JLabel("—");

    public DashboardFrame() {
        Ui.prepareFrame(this, "Dashboard Kasir Minimarket");
        User user = Session.getCurrentUser();
        JPanel page = Ui.page();
        JPanel header = new JPanel(new BorderLayout(8, 8));
        header.setOpaque(false);
        Ui.setHeader(header, "Ringkasan", Ui.STUDENT + "  ·  " + user.getNama());
        JLabel role = new JLabel(user.getRole().equals("admin") ? "ADMIN" : "KASIR");
        role.setForeground(Ui.BLUE);
        role.setFont(role.getFont().deriveFont(java.awt.Font.BOLD, 12f));
        header.add(role, BorderLayout.EAST);
        page.add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(12, 22));
        body.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 4, 12, 12));
        metrics.setOpaque(false);
        metrics.add(metric("Transaksi Hari Ini", transactionsValue));
        metrics.add(metric("Omzet Hari Ini", revenueValue));
        metrics.add(metric("Jenis Barang", productsValue));
        metrics.add(metric("Stok Menipis (<= 5)", lowStockValue));
        body.add(metrics, BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridLayout(2, 3, 12, 12));
        menu.setOpaque(false);
        addMenu(menu, "Transaksi Baru", "Catat penjualan dan cetak struk.",
                () -> new TransaksiKasirFrame().setVisible(true), true);
        addMenu(menu, "Riwayat Transaksi", "Cari transaksi sebelumnya.",
                () -> new RiwayatTransaksiFrame().setVisible(true), false);
        if (Session.isAdmin()) {
            addMenu(menu, "Master Barang", "Atur barang, stok, dan kategori.",
                    () -> new MasterBarangFrame().setVisible(true), false);
            addMenu(menu, "Manajemen User", "Kelola akun dan status pengguna.",
                    () -> new ManajemenUserFrame().setVisible(true), false);
        }
        addMenu(menu, "Laporan", "Lihat ringkasan penjualan dan stok.",
                () -> new LaporanFrame().setVisible(true), false);
        addMenu(menu, "Keluar", "Akhiri sesi kasir.", this::logout, false);
        body.add(menu, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);

        JButton refreshButton = Ui.button("Perbarui ringkasan");
        refreshButton.addActionListener(event -> loadSummary());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(refreshButton);
        page.add(footer, BorderLayout.SOUTH);
        add(page);
        setSize(980, 650);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        loadSummary();
    }

    private JPanel metric(String title, JLabel value) {
        JPanel card = Ui.cardPanel(new BorderLayout(10, 0));
        JPanel accent = new JPanel();
        accent.setBackground(Ui.BLUE);
        accent.setPreferredSize(new Dimension(4, 48));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel heading = Ui.sectionLabel(title);
        value.setFont(value.getFont().deriveFont(java.awt.Font.BOLD, 21f));
        value.setForeground(Ui.NAVY);
        text.add(heading);
        text.add(Box.createVerticalStrut(8));
        text.add(value);
        card.add(accent, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private void loadSummary() {
        try {
            int[] summary = salesDAO.getTodaySummary();
            transactionsValue.setText(String.valueOf(summary[0]));
            revenueValue.setText(RupiahUtil.format(summary[1]));
            productsValue.setText(String.valueOf(itemDAO.findAll("").size()));
            lowStockValue.setText(String.valueOf(summary[2]));
        } catch (Exception exception) {
            Ui.error(this, exception);
        }
    }

    private void addMenu(JPanel panel, String title, String description, Runnable action, boolean primary) {
        JPanel tile = Ui.cardPanel(new BorderLayout(8, 12));
        JPanel text = new JPanel(new GridLayout(2, 1, 2, 4));
        text.setOpaque(false);
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        heading.setForeground(Ui.NAVY);
        JLabel detail = new JLabel(description);
        detail.setForeground(Ui.MUTED);
        text.add(heading);
        text.add(detail);
        JButton button = primary ? Ui.primaryButton("Buka") : Ui.button("Buka");
        button.addActionListener(event -> action.run());
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(button);
        tile.add(text, BorderLayout.CENTER);
        tile.add(buttonRow, BorderLayout.SOUTH);
        panel.add(tile);
    }

    private void logout() {
        Session.end();
        new LoginFrame().setVisible(true);
        dispose();
    }
}
