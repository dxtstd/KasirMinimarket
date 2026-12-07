package com.minimarket.kasir.dao;

import com.minimarket.kasir.config.DatabaseConnection;
import com.minimarket.kasir.model.Barang;
import com.minimarket.kasir.model.DetailPenjualan;
import com.minimarket.kasir.model.Penjualan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PenjualanDAO {
    public String nextInvoiceNumber() throws SQLException {
        String sql = "SELECT COALESCE(MAX(CAST(SUBSTRING(no_faktur, 8) AS UNSIGNED)), 0) + 1 "
                + "AS nomor FROM penjualan WHERE no_faktur LIKE ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, "INV098-%");
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return String.format("INV098-%04d", result.getInt("nomor"));
            }
        }
    }

    public void save(String invoice, int userId, List<Barang> items, List<Integer> quantities,
            int total, int discount, int paid) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int change = paid - (total - discount);
                String saleSql = "INSERT INTO penjualan(no_faktur,tanggal,id_user,total,diskon,bayar,kembalian) "
                        + "VALUES(?,NOW(),?,?,?,?,?)";
                int saleId;
                try (PreparedStatement sale = connection.prepareStatement(saleSql, Statement.RETURN_GENERATED_KEYS)) {
                    sale.setString(1, invoice);
                    sale.setInt(2, userId);
                    sale.setInt(3, total);
                    sale.setInt(4, discount);
                    sale.setInt(5, paid);
                    sale.setInt(6, change);
                    sale.executeUpdate();
                    try (ResultSet keys = sale.getGeneratedKeys()) {
                        if (!keys.next()) throw new SQLException("ID transaksi tidak berhasil dibuat.");
                        saleId = keys.getInt(1);
                    }
                }

                String detailSql = "INSERT INTO detail_penjualan(id_penjualan,id_barang,harga_beli,harga,qty,subtotal) "
                        + "VALUES(?,?,?,?,?,?)";
                try (PreparedStatement detail = connection.prepareStatement(detailSql)) {
                    for (int i = 0; i < items.size(); i++) {
                        Barang item = items.get(i);
                        int qty = quantities.get(i);
                        detail.setInt(1, saleId);
                        detail.setInt(2, item.getId());
                        detail.setInt(3, item.getHargaBeli());
                        detail.setInt(4, item.getHargaJual());
                        detail.setInt(5, qty);
                        detail.setInt(6, item.getHargaJual() * qty);
                        detail.executeUpdate();
                    }
                }
                String stockSql = "UPDATE barang SET stok=stok-? WHERE id_barang=? AND stok>=?";
                try (PreparedStatement stock = connection.prepareStatement(stockSql)) {
                    for (int i = 0; i < items.size(); i++) {
                        Barang item = items.get(i);
                        int qty = quantities.get(i);
                        stock.setInt(1, qty);
                        stock.setInt(2, item.getId());
                        stock.setInt(3, qty);
                        if (stock.executeUpdate() != 1) {
                            throw new SQLException("Stok " + item.getNama() + " berubah atau tidak mencukupi.");
                        }
                    }
                }
                connection.commit();
            } catch (SQLException | RuntimeException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<Penjualan> findSales(LocalDate from, LocalDate to) throws SQLException {
        List<Penjualan> sales = new ArrayList<>();
        String sql = "SELECT p.id_penjualan,p.no_faktur,p.tanggal,u.nama,p.total,p.diskon,p.bayar,p.kembalian "
                + "FROM penjualan p JOIN user u ON u.id_user=p.id_user "
                + "WHERE p.tanggal >= ? AND p.tanggal < ? ORDER BY p.tanggal DESC";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
            statement.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) sales.add(new Penjualan(result.getInt("id_penjualan"),
                        result.getString("no_faktur"), result.getTimestamp("tanggal").toLocalDateTime(),
                        result.getString("nama"), result.getInt("total"), result.getInt("diskon"),
                        result.getInt("bayar"), result.getInt("kembalian"), new ArrayList<>()));
            }
        }
        return sales;
    }

    public Penjualan findByInvoice(String invoice) throws SQLException {
        String sql = "SELECT p.id_penjualan,p.no_faktur,p.tanggal,u.nama,p.total,p.diskon,p.bayar,p.kembalian "
                + "FROM penjualan p JOIN user u ON u.id_user=p.id_user WHERE p.no_faktur=?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, invoice);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) return null;
                int id = result.getInt("id_penjualan");
                return new Penjualan(id, result.getString("no_faktur"),
                        result.getTimestamp("tanggal").toLocalDateTime(), result.getString("nama"),
                        result.getInt("total"), result.getInt("diskon"), result.getInt("bayar"),
                        result.getInt("kembalian"), findDetails(connection, id));
            }
        }
    }

    public int[] getTodaySummary() throws SQLException {
        String salesSql = "SELECT COUNT(*),COALESCE(SUM(total-diskon),0) FROM penjualan "
                + "WHERE tanggal >= ? AND tanggal < ?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement salesStatement = connection.prepareStatement(salesSql)) {
            LocalDate today = LocalDate.now();
            salesStatement.setTimestamp(1, Timestamp.valueOf(today.atStartOfDay()));
            salesStatement.setTimestamp(2, Timestamp.valueOf(today.plusDays(1).atStartOfDay()));
            try (ResultSet result = salesStatement.executeQuery()) {
                result.next();
                int count = result.getInt(1);
                int revenue = result.getInt(2);
                try (PreparedStatement stockStatement = connection.prepareStatement(
                        "SELECT COUNT(*) FROM barang WHERE stok<=?")) {
                    stockStatement.setInt(1, 5);
                    try (ResultSet stock = stockStatement.executeQuery()) {
                        stock.next();
                        return new int[]{count, revenue, stock.getInt(1)};
                    }
                }
            }
        }
    }

    public List<Object[]> salesReport(LocalDate from, LocalDate to) throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT COUNT(*),COALESCE(SUM(total-diskon),0),COALESCE(SUM(diskon),0) "
                + "FROM penjualan WHERE tanggal>=? AND tanggal<?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            setDates(statement, from, to);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                rows.add(new Object[]{"Jumlah transaksi", result.getInt(1)});
                rows.add(new Object[]{"Total omzet", result.getInt(2)});
                rows.add(new Object[]{"Total diskon", result.getInt(3)});
            }
        }
        return rows;
    }

    public List<Object[]> bestSellingReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT b.kode_barang,b.nama_barang,SUM(d.qty) AS qty,SUM(d.subtotal) AS omzet "
                + "FROM detail_penjualan d JOIN penjualan p ON p.id_penjualan=d.id_penjualan "
                + "JOIN barang b ON b.id_barang=d.id_barang WHERE p.tanggal>=? AND p.tanggal<? "
                + "GROUP BY b.id_barang,b.kode_barang,b.nama_barang ORDER BY SUM(d.qty) DESC";
        return queryReport(sql, from, to, 4);
    }

    public List<Object[]> stockReport() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT kode_barang,nama_barang,satuan,stok,harga_jual FROM barang ORDER BY stok,nama_barang";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                rows.add(new Object[]{result.getString(1), result.getString(2),
                    result.getString(3), result.getInt(4), result.getInt(5)});
            }
        }
        return rows;
    }

    public List<Object[]> grossProfitReport(LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT b.kode_barang,b.nama_barang,SUM(d.qty) AS qty,"
                + "SUM((d.harga-d.harga_beli)*d.qty) AS laba "
                + "FROM detail_penjualan d JOIN penjualan p ON p.id_penjualan=d.id_penjualan "
                + "JOIN barang b ON b.id_barang=d.id_barang WHERE p.tanggal>=? AND p.tanggal<? "
                + "GROUP BY b.id_barang,b.kode_barang,b.nama_barang ORDER BY laba DESC";
        return queryReport(sql, from, to, 4);
    }

    private List<Object[]> queryReport(String sql, LocalDate from, LocalDate to, int columns)
            throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            setDates(statement, from, to);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Object[] row = new Object[columns];
                    for (int i = 0; i < columns; i++) row[i] = result.getObject(i + 1);
                    rows.add(row);
                }
            }
        }
        return rows;
    }

    private void setDates(PreparedStatement statement, LocalDate from, LocalDate to) throws SQLException {
        statement.setTimestamp(1, Timestamp.valueOf(from.atStartOfDay()));
        statement.setTimestamp(2, Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
    }

    private List<DetailPenjualan> findDetails(Connection connection, int saleId) throws SQLException {
        List<DetailPenjualan> details = new ArrayList<>();
        String sql = "SELECT b.nama_barang,d.harga_beli,d.harga,d.qty,d.subtotal "
                + "FROM detail_penjualan d JOIN barang b ON b.id_barang=d.id_barang WHERE d.id_penjualan=?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, saleId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) details.add(new DetailPenjualan(result.getString(1),
                        result.getInt(2), result.getInt(3), result.getInt(4), result.getInt(5)));
            }
        }
        return details;
    }
}
