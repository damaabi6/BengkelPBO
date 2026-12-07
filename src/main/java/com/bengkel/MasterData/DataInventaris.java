package com.bengkel.MasterData;

import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Enums.TipeSparepart;
import com.bengkel.Main;
import com.bengkel.Utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataInventaris {

    public static List<Sparepart> getAllSparepart() {
        List<Sparepart> listSparepart = new ArrayList<>();
        String sql = "SELECT id, tipe, harga_beli, harga_jual, stok FROM inventaris";
        try (Connection conn = DBUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Looping setiap baris hasil query database
            while (rs.next()) {
                int id = rs.getInt("id");
                TipeSparepart tipeSparepart = TipeSparepart.valueOf(rs.getString("tipe"));
                double hargaBeli = rs.getDouble("harga_beli");
                double hargaJual = rs.getDouble("harga_jual");
                int stok = rs.getInt("stok");

                // Buat objek sparepart baru dan masukkan ke list
                Sparepart sparepart = new Sparepart(id, tipeSparepart, hargaBeli, hargaJual, stok);

                listSparepart.add(sparepart);
            }
            System.out.println("[InventarisDB] Berhasil memuat/memperbarui data sparepart dari database.");

        } catch (SQLException e) {
            System.out.println("[InventarisDB Error] Gagal mengambil data sparepart: " + e.getMessage());
        }
        return listSparepart;
    }

    public static Sparepart getSparepartFromID(int id) {
        for (Sparepart i : Main.staticSparepartList) {
            if (i.getId() == id)
                return i;
        }
        return null;
    }

    public static double getHargaJual(int id) {
        for (Sparepart i : Main.staticSparepartList) {
            if (i.getId() == id)
                return i.getHargaJual();
        }
        return 0;
    }

    public static boolean modifyStokSparepart(int id, int modifier) {
        String sql = "UPDATE inventaris SET stok = stok + ? WHERE id = ? AND stok + ? >= 0"; // kondisi AND agar hasil stok tidak dibawah 0
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, modifier);
            pstmt.setInt(2, id);
            pstmt.setInt(3, modifier);
            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                System.out.println("[InventarisDB Error] Sparepart tidak ditemukan atau stok tidak cukup");
                return false;
            }
            System.out.println("[InventarisDB] Berhasil mengupdate stok");
            return true;

        } catch (SQLException e) {
            System.out.println("[InventarisDB Error] Gagal update stok: " + e.getMessage());
            return false;
        }
    }

    public static boolean insertRiwayatInventaris(String tanggal, TipeSparepart sparepart, int perubahan) {
        String sql = "INSERT INTO riwayat_inventaris (tanggal, sparepart, perubahan) VALUES (?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tanggal);
            pstmt.setString(2, sparepart.toString());
            pstmt.setInt(3, perubahan);

            pstmt.executeUpdate();
            System.out.println("[InventarisDB] Data riwayat " + sparepart + " berhasil ditambahkan.");
            return true;
        } catch (SQLException e) {
            System.out.println("[InventarisDB Error] Gagal insert data: " + e.getMessage());
            return false;
        }
    }
}
