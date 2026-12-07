package com.minimarket.kasir.dao;

import com.minimarket.kasir.config.DatabaseConnection;
import com.minimarket.kasir.model.Kategori;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriDAO {
    public List<Kategori> findAll() throws SQLException {
        List<Kategori> categories = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT id_kategori, nama_kategori FROM kategori ORDER BY nama_kategori");
                ResultSet result = statement.executeQuery()) {
            while (result.next()) categories.add(new Kategori(
                    result.getInt("id_kategori"), result.getString("nama_kategori")));
        }
        return categories;
    }

    public void add(String name) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO kategori(nama_kategori) VALUES(?)")) {
            statement.setString(1, name);
            statement.executeUpdate();
        }
    }
}
