package com.bengkel.Utils;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import java.security.SecureRandom;

public class DBUtils {

    private static final SecureRandom RANDOM = new SecureRandom();
    public static String generateRandomId() {
        // angka acak diformat menjadi 8 digit
        int randomNumber = RANDOM.nextInt(100000000);
        return String.format("%08d", randomNumber);
    }

    public static Connection getConnection() throws SQLException {
        File dbFile = new File(System.getProperty("user.dir"), "databaseBengkel.db");
        String url = "jdbc:sqlite:" + dbFile.getAbsolutePath();

        System.out.println(url);

        Connection conn = DriverManager.getConnection(url);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
            stmt.execute("PRAGMA busy_timeout = 5000;");
        } catch (SQLException e) {
            conn.close();
            throw e;
        }
        return conn;
    }

    public static void dropTable(String tableName) {
        String sql = "DROP TABLE IF EXISTS " + tableName;

        try (Connection conn = getConnection();
            Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("[DBUtils] Tabel '" + tableName + "' berhasil dihapus dari database.");
        } catch (SQLException e) {
            System.out.println("[DBUtils Error] Gagal menghapus tabel: " + e.getMessage());
        }
    }

    // Jangan pernah panggil, kopas dan sesuaiin di main klo mau buat tabel
    private void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     " id TEXT PRIMARY KEY, " +
                     " password TEXT NOT NULL, " +
                     " nama TEXT NOT NULL, " +
                     " admin BOOLEAN)";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("[DBUtils] Tabel 'users' berhasil disiapkan.");
        } catch (SQLException e) {
            System.out.println("[DBUtils Error] Gagal membuat tabel: " + e.getMessage());
        }
    }

}
