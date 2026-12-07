package com.minimarket.kasir.dao;

import com.minimarket.kasir.config.DatabaseConnection;
import com.minimarket.kasir.model.User;
import com.minimarket.kasir.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT id_user, nama, username, role, aktif FROM user "
                + "WHERE username = ? AND password_hash = ? AND aktif = 1";
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, PasswordUtil.sha256(password));
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? map(result) : null;
            }
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "SELECT id_user, nama, username, role, aktif FROM user ORDER BY id_user");
                ResultSet result = statement.executeQuery()) {
            while (result.next()) users.add(map(result));
        }
        return users;
    }

    public void save(int id, String nama, String username, String role, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (id == 0) {
                String sql = "INSERT INTO user(nama, username, password_hash, role, aktif) VALUES(?,?,?,?,1)";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, nama);
                    statement.setString(2, username);
                    statement.setString(3, PasswordUtil.sha256(password));
                    statement.setString(4, role);
                    statement.executeUpdate();
                }
            } else {
                String sql = password.isBlank()
                        ? "UPDATE user SET nama=?, username=?, role=? WHERE id_user=?"
                        : "UPDATE user SET nama=?, username=?, role=?, password_hash=? WHERE id_user=?";
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setString(1, nama);
                    statement.setString(2, username);
                    statement.setString(3, role);
                    if (password.isBlank()) statement.setInt(4, id);
                    else {
                        statement.setString(4, PasswordUtil.sha256(password));
                        statement.setInt(5, id);
                    }
                    statement.executeUpdate();
                }
            }
        }
    }

    public void setActive(int id, boolean active) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE user SET aktif=? WHERE id_user=?")) {
            statement.setBoolean(1, active);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    public void resetPassword(int id, String password) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE user SET password_hash=? WHERE id_user=?")) {
            statement.setString(1, PasswordUtil.sha256(password));
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    private User map(ResultSet result) throws SQLException {
        return new User(result.getInt("id_user"), result.getString("nama"),
                result.getString("username"), result.getString("role"), result.getBoolean("aktif"));
    }
}
