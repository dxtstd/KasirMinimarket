package com.minimarket.kasir.dao;

import com.minimarket.kasir.config.DatabaseConnection;
import com.minimarket.kasir.model.Barang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BarangDAO {
    private static final String SELECT = "SELECT b.id_barang,b.kode_barang,b.nama_barang,"
            + "b.id_kategori,k.nama_kategori,b.satuan,b.harga_beli,b.harga_jual,b.stok "
            + "FROM barang b JOIN kategori k ON k.id_kategori=b.id_kategori ";

    public List<Barang> findAll(String query) throws SQLException {
        List<Barang> items = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT
                        + "WHERE b.kode_barang LIKE ? OR b.nama_barang LIKE ? ORDER BY b.nama_barang")) {
            statement.setString(1, "%" + query + "%");
            statement.setString(2, "%" + query + "%");
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) items.add(map(result));
            }
        }
        return items;
    }

    public List<Barang> findInStock() throws SQLException {
        List<Barang> items = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        SELECT + "WHERE b.stok > 0 ORDER BY b.nama_barang");
                ResultSet result = statement.executeQuery()) {
            while (result.next()) items.add(map(result));
        }
        return items;
    }

    public Barang findByCode(String code) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(SELECT + "WHERE b.kode_barang=?")) {
            statement.setString(1, code);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public void save(int id, String code, String name, int categoryId, String unit,
            int buyPrice, int sellPrice, int stock) throws SQLException {
        String sql = id == 0
                ? "INSERT INTO barang(kode_barang,nama_barang,id_kategori,satuan,harga_beli,harga_jual,stok) VALUES(?,?,?,?,?,?,?)"
                : "UPDATE barang SET kode_barang=?,nama_barang=?,id_kategori=?,satuan=?,harga_beli=?,harga_jual=?,stok=? WHERE id_barang=?";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setString(2, name);
            statement.setInt(3, categoryId);
            statement.setString(4, unit);
            statement.setInt(5, buyPrice);
            statement.setInt(6, sellPrice);
            statement.setInt(7, stock);
            if (id != 0) statement.setInt(8, id);
            statement.executeUpdate();
        }
    }

    private Barang map(ResultSet result) throws SQLException {
        return new Barang(result.getInt("id_barang"), result.getString("kode_barang"),
                result.getString("nama_barang"), result.getString("nama_kategori"),
                result.getInt("id_kategori"), result.getString("satuan"),
                result.getInt("harga_beli"), result.getInt("harga_jual"), result.getInt("stok"));
    }
}
