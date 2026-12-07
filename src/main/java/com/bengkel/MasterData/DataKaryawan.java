package com.bengkel.MasterData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.Karyawan.User;
import com.bengkel.Enums.StatusMekanik;
import com.bengkel.Utils.DBUtils;
import com.bengkel.Main;
import com.bengkel.Class.Karyawan.Admin;
import com.bengkel.Class.Karyawan.Petugas;

public class DataKaryawan {

    public static List<User> getAllUsers() {
        List<User> daftarUser = new ArrayList<>();
        String sql = "SELECT id, username, password, admin FROM users";

        try (Connection conn = DBUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Looping setiap baris hasil query database
            while (rs.next()) {
                String id = rs.getString("id");
                String username = rs.getString("username");
                String password = rs.getString("password");
                boolean admin = rs.getBoolean("admin");

                // Buat objek User baru dan masukkan ke list
                User user;
                if (admin) {
                    user = new Admin(id, username, password);
                } else {
                    user = new Petugas(id, username, password);
                }

                daftarUser.add(user);
            }
            System.out.println("[KaryawanDB] Berhasil memuat/memperbarui data user dari database.");

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal mengambil data user: " + e.getMessage());
        }

        return daftarUser;
    }

    public static List<Mekanik> getAllMekanik() {
        List<Mekanik> daftarMekanik = new ArrayList<>();
        String sql = "SELECT id, nama, status FROM mekanik";

        try (Connection conn = DBUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Looping setiap baris hasil query database
            while (rs.next()) {
                String id = rs.getString("id");
                String nama = rs.getString("nama");
                StatusMekanik status = StatusMekanik.valueOf(rs.getString("status"));

                // Buat objek Mekanik baru dan masukkan ke list
                Mekanik mekanik = new Mekanik(id, nama, status);

                daftarMekanik.add(mekanik);
            }
            System.out.println("[KaryawanDB] Berhasil memuat/memperbarui data mekanik dari database.");

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal mengambil data mekanik: " + e.getMessage());
        }

        return daftarMekanik;
    }

    public static void insertUser(String username, String password, boolean admin) {
    // Query untuk insert user baru
    String insertSql = "INSERT INTO users (id, username, password, admin) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBUtils.getConnection()) {

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, DBUtils.generateRandomId());
                insertStmt.setString(2, username);
                insertStmt.setString(3, password);
                insertStmt.setBoolean(4, admin);

                insertStmt.executeUpdate();
                System.out.println("[KaryawanDB] Data user " + username + " berhasil ditambahkan.");
                
                // Update static list users di Main
                Main.staticUsersList = getAllUsers();
            }

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal insert data: " + e.getMessage());
        }
    }

    public static void insertMekanik(String nama) {
        // Query untuk insert mekanik baru
        String sql = "INSERT INTO mekanik (id, nama, status) VALUES (?, ?, ?)";

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, DBUtils.generateRandomId());
            pstmt.setString(2, nama);
            pstmt.setString(3, StatusMekanik.Standby.toString());

            pstmt.executeUpdate();
            System.out.println("[KaryawanDB] Data mekanik " + nama + " berhasil ditambahkan.");

            // Update static list mekanik di Main
            Main.staticMekanikList = getAllMekanik();

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal insert data: " + e.getMessage());
        }
    }

    public static boolean updateStatusMekanik(Mekanik mekanik, StatusMekanik status) {
        String sql = "UPDATE mekanik SET status = ? WHERE id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.toString());
            pstmt.setString(2, mekanik.getId());

            pstmt.executeUpdate();
            System.out.println("[KaryawanDB] Status mekanik " + mekanik.getNama() + " berhasil diupdate.");
            return true;

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal update status: " + e.getMessage());
            return false;
        }
    }

    public static Mekanik getMekanikById(String mekanik_id) {
        for (Mekanik mekanik : Main.staticMekanikList) {
            if (mekanik.getId().equals(mekanik_id))
                return mekanik;
        }
        return null;
    }

    public static boolean deleteUser(String inputUser) {
        if(inputUser.equals("Admin1")) {
            System.out.println("[KaryawanDB Error] User 'Admin1' tidak dapat dihapus");
            return false;
        }
        String sql = "DELETE FROM users WHERE (id = ? OR username = ?)";

        try (Connection conn = DBUtils.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, inputUser);
            pstmt.setString(2, inputUser);

            int barisTerhapus = pstmt.executeUpdate();

            if (barisTerhapus > 0) {
                System.out.println("[KaryawanDB] Berhasil menghapus user dengan ID/Nama: " + inputUser);
                return true;
            } else {
                System.out.println("[KaryawanDB] Data dengan ID/Nama tersebut tidak ditemukan.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal menghapus data: " + e.getMessage());
            return false;
        }
    }

     public static boolean deleteMekanik(String inputMekanik) {
        String sql = "DELETE FROM mekanik WHERE (id = ? OR nama = ?)";

        try (Connection conn = DBUtils.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, inputMekanik);
            pstmt.setString(2, inputMekanik);
            
            int barisTerhapus = pstmt.executeUpdate();
            
            if (barisTerhapus > 0) {
                System.out.println("[KaryawanDB] Berhasil menghapus mekanik dengan ID/Nama: " + inputMekanik);
                return true;
            } else {
                System.out.println("[KaryawanDB] Data dengan ID/Nama tersebut tidak ditemukan.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal menghapus data: " + e.getMessage());
            return false;
        }
    }

}
