package com.bengkel.MasterData;

import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.KendaraanPelanggan.*;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.Enums.StatusMekanik;
import com.bengkel.Main;
import com.bengkel.Utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataKendaraanPelanggan {

    public static List<Kendaraan> getAllKendaraan() {
        List<Kendaraan> daftarKendaraan = new ArrayList<>();
        String sql = "SELECT id, pemilik_id, mekanik_id, jenis, tahun, model, merk, status, cc FROM kendaraan";

        try (Connection conn = DBUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Looping setiap baris hasil query database
            while (rs.next()) {
                String id = rs.getString("id");
                String pemilikId = rs.getString("pemilik_id");
                String mekanikId = rs.getString("mekanik_id");
                String jenis = rs.getString("jenis");
                String tahun = rs.getString("tahun");
                String model = rs.getString("model");
                String merk = rs.getString("merk");
                StatusKendaraan status = StatusKendaraan.valueOf(rs.getString("status"));
                int cc = rs.getInt("cc");
                // Buat objek Kendaraan baru dan masukkan ke list
                Kendaraan kendaraan = switch (jenis) {
                    case JenisKendaraan.Motor -> new Motor(id, pemilikId, mekanikId, tahun, model, merk, status, cc);
                    case JenisKendaraan.Mobil -> new Mobil(id, pemilikId, mekanikId, tahun, model, merk, status, cc);
                    case JenisKendaraan.Sepeda -> new Sepeda(id, pemilikId, mekanikId, tahun, model, merk, status);
                    default -> new Mobil(id, pemilikId, mekanikId, tahun, model, merk, status, cc);
                };

                daftarKendaraan.add(kendaraan);
            }
            System.out.println("[KendaraanDB] Berhasil memuat/memperbarui data kendaraan dari database.");

        } catch (SQLException e) {
            System.out.println("[KendaraanDB Error] Gagal mengambil data kendaraan: " + e.getMessage());
        }

        return daftarKendaraan;
    }

    public static List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> daftarPelanggan = new ArrayList<>();
        String sql = "SELECT id, nama, is_member FROM pelanggan";

        try (Connection conn = DBUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Looping setiap baris hasil query database
            while (rs.next()) {
                String id = rs.getString("id");
                String nama = rs.getString("nama");
                boolean isMember = rs.getBoolean("is_member");

                // Buat objek Pelanggan baru dan masukkan ke list
                Pelanggan pelanggan = new Pelanggan(id, nama, isMember);
                daftarPelanggan.add(pelanggan);
            }
            System.out.println("[PelangganDB] Berhasil memuat/memperbarui data pelanggan dari database.");

        } catch (SQLException e) {
            System.out.println("[PelangganDB Error] Gagal mengambil data pelanggan: " + e.getMessage());
        }

        return daftarPelanggan;
    }

    public static boolean insertKendaraan(String pemilikId, String jenis, String tahun, String model, String merk, StatusKendaraan status, int cc) {
        // Query untuk insert kendaraan baru
        String insertSql = "INSERT INTO kendaraan (id, pemilik_id, jenis, tahun, model, merk, status, cc) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtils.getConnection()) {

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, DBUtils.generateRandomId());
                insertStmt.setString(2, pemilikId);
                insertStmt.setString(3, jenis);
                insertStmt.setString(4, tahun);
                insertStmt.setString(5, model);
                insertStmt.setString(6, merk);
                insertStmt.setString(7, status.toString());
                insertStmt.setInt(8, cc);

                insertStmt.executeUpdate();
                System.out.println("[KendaraanDB] Data " + jenis + " " + model + " berhasil ditambahkan.");

                return true;
            }

        } catch (SQLException e) {
            System.out.println("[KendaraanDB Error] Gagal insert data kendaraan: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateStatusKendaraan(Kendaraan kendaraan, StatusKendaraan status) {
        String sql = "UPDATE kendaraan SET status = ? WHERE id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status.toString());
            pstmt.setString(2, kendaraan.getId());

            pstmt.executeUpdate();
            System.out.println("[KaryawanDB] Status kendaraan berhasil diupdate.");
            return true;

        } catch (SQLException e) {
            System.out.println("[KaryawanDB Error] Gagal update status: " + e.getMessage());
            return false;
        }
    }

    public static void insertPelanggan(String nama, boolean isMember) {
        // Query untuk insert pelanggan baru
        String insertSql = "INSERT INTO pelanggan (id, nama, is_member) " +
                "VALUES (?, ?, ?)";

        try (Connection conn = DBUtils.getConnection()) {

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, DBUtils.generateRandomId());
                insertStmt.setString(2, nama);
                insertStmt.setBoolean(3, isMember);

                insertStmt.executeUpdate();
                System.out.println("[PelangganDB] Data pelanggan " + nama + " berhasil ditambahkan.");

                // Update static list kendaraan di Main
                Main.staticPelangganList = getAllPelanggan();
            }

        } catch (SQLException e) {
            System.out.println("[PelangganDB Error] Gagal insert data pelanggan: " + e.getMessage());
        }
    }

    public static Pelanggan getpelangganById(String pelanggan_id) {
        for (Pelanggan pelanggan : Main.staticPelangganList) {
            if (pelanggan.getId().equals(pelanggan_id))
                return pelanggan;
        }
        return null;
    }

    public static Kendaraan getKendaraanById(String kendaraan_id) {
        for (Kendaraan kendaraan : Main.staticKendaraanList) {
            if (kendaraan.getId().equals(kendaraan_id))
                return kendaraan;
        }
        return null;
    }

    public static boolean deleteKendaraan(String id) {
        String sql = "DELETE FROM kendaraan WHERE (id = ?)";

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            int barisTerhapus = pstmt.executeUpdate();

            if (barisTerhapus > 0) {
                System.out.println("[KendaraanDB] Berhasil menghapus kendaraan dengan ID: " + id);
                return true;
            } else {
                System.out.println("[KendaraanDB] Data dengan ID tersebut tidak ditemukan.");
                return false;
            }

        } catch (SQLException e) {
            System.out.println("[KendaraanDB Error] Gagal menghapus data: " + e.getMessage());
            return false;
        }
    }

    public static void deletePelanggan(String id) {
        String sql = "DELETE FROM pelanggan WHERE (id = ?)";

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, id);
            int barisTerhapus = pstmt.executeUpdate();

            if (barisTerhapus > 0) {
                System.out.println("[PelangganDB] Berhasil menghapus pelanggan dengan ID: " + id);
                // Update static list pelanggan di Main
                Main.staticPelangganList = getAllPelanggan();
            } else {
                System.out.println("[PelangganDB] Data dengan ID tersebut tidak ditemukan.");
            }

        } catch (SQLException e) {
            System.out.println("[PelangganDB Error] Gagal menghapus data: " + e.getMessage());
        }
    }
}
