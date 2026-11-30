package com.bengkel.MasterData;

import com.bengkel.Class.Inventaris.Sparepart;
import com.bengkel.Class.Inventaris.SparepartMesin;
import com.bengkel.Class.Karyawan.Admin;
import com.bengkel.Class.Karyawan.Petugas;
import com.bengkel.Class.Karyawan.User;
import com.bengkel.Class.KendaraanPelanggan.Kendaraan;
import com.bengkel.Class.KendaraanPelanggan.Mobil;
import com.bengkel.Class.KendaraanPelanggan.Motor;
import com.bengkel.Class.KendaraanPelanggan.Pelanggan;
import com.bengkel.Enums.TipeSparepartMesin;
import com.bengkel.Enums.TipeSparepartUmum;
import com.bengkel.Main;
import com.bengkel.Utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DataKendaraanPelanggan {

    public static List<Kendaraan> getAllKendaraan() {
        List<Kendaraan> daftarKendaraan = new ArrayList<>();
        String sql = "SELECT id, pemilik_id, mekanik_id, jenis, tahun, model, merk FROM kendaraan";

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

                // Buat objek Kendaraan baru dan masukkan ke list
                Kendaraan kendaraan = switch (jenis) {
                    case "Motor" -> new Motor(pemilikId, mekanikId, tahun, model, merk);
                    default -> new Mobil(pemilikId, mekanikId, tahun, model, merk);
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

    public static void insertKendaraan(String pemilikId, String mekanikId, String jenis, String tahun, String model, String merk) {
        // Query untuk insert kendaraan baru
        String insertSql = "INSERT INTO kendaraan (id, pemilik_id, mekanik_id, jenis, tahun, model, merk) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBUtils.getConnection()) {

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, DBUtils.generateRandomId());
                insertStmt.setString(2, pemilikId);
                insertStmt.setString(3, mekanikId);
                insertStmt.setString(4, jenis);
                insertStmt.setString(5, tahun);
                insertStmt.setString(6, model);
                insertStmt.setString(7, merk);

                insertStmt.executeUpdate();
                System.out.println("[KendaraanDB] Data " + jenis + " " + model + " berhasil ditambahkan.");

                // Update static list kendaraan di Main
                Main.staticKendaraanList = getAllKendaraan();
            }

        } catch (SQLException e) {
            System.out.println("[KendaraanDB Error] Gagal insert data kendaraan: " + e.getMessage());
        }
    }

    public static void insertPelanggan(String nama, boolean isMember) {
        // Query untuk insert kendaraan baru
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
                Main.staticKendaraanList = getAllKendaraan();
            }

        } catch (SQLException e) {
            System.out.println("[PelangganDB Error] Gagal insert data pelanggan: " + e.getMessage());
        }
    }
}
