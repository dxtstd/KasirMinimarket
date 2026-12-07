package com.minimarket.kasir.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {

    private static final String URL = "jdbc:mysql://172.21.1.5:23306/db_kasir_098"
            + "?serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true&useSSL=false";
    private static final String USER = System.getenv().getOrDefault("KASIR_DB_USER", "app_kasir");
    private static final String PASSWORD = System.getenv().getOrDefault("KASIR_DB_PASSWORD", "Kasir098!");

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
