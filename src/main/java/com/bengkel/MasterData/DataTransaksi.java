package com.bengkel.MasterData;

import com.bengkel.Class.InventarisTransaksi.RiwayatServis;
import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.KendaraanPelanggan.Kendaraan;
import com.bengkel.Class.KendaraanPelanggan.Pelanggan;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.Enums.StatusMekanik;
import com.bengkel.Utils.DBUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataTransaksi {

    public static List<RiwayatServis> getAllRiwayatService() {
        List<RiwayatServis> listRiwayat = new ArrayList<>();
        String sql = "SELECT id, kendaraan_id, mekanik_id, tanggal_masuk, tanggal_selesai, riwayat_inventaris_id FROM riwayat_servis";

        try (Connection conn = DBUtils.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Looping setiap baris hasil query database
            while (rs.next()) {
                int id = rs.getInt("id");
                String kendaraanId = rs.getString("kendaraan_id");
                String mekanikId = rs.getString("mekanik_id");
                String tanggalMasuk = rs.getString("tanggal_masuk");
                String tanggalSelesai = rs.getString("tanggal_selesai");
                int riwayatInventarisId = rs.getInt("riwayat_inventaris_id");

                RiwayatServis riwayatServis = new RiwayatServis(id, kendaraanId, mekanikId, tanggalMasuk, tanggalSelesai, riwayatInventarisId);
                listRiwayat.add(riwayatServis);
            }
            System.out.println("[TransaksiDB] Berhasil memuat/memperbarui data riwayat servis dari database.");

        } catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal mengambil data riwayat servis: " + e.getMessage());
        }

        return listRiwayat;
    }

    public static boolean assignMekanik(Kendaraan kendaraan, Mekanik mekanik) {
        String sql = "UPDATE kendaraan SET mekanik_id = ?, status = ? WHERE id = ?";
        String kendaraanId = kendaraan.getId();
        String mekanikId = mekanik.getId();
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, mekanikId);
            pstmt.setString(2, StatusKendaraan.Diservis.toString());
            pstmt.setString(3, kendaraanId);

            int rows = pstmt.executeUpdate();
            if (rows == 0) {
                System.out.println("[TransaksiDB] Kendaraan " + kendaraan.getId() + " tidak ditemukan");
                return false;
            }
            System.out.println("[TransaksiDB] Berhasil update mekanik_id " + mekanikId + " pada kendaraan " + kendaraanId);
            if (!mekanik.getStatus().equals(StatusMekanik.Assigned))
                DataKaryawan.updateStatusMekanik(mekanik, StatusMekanik.Assigned);
            return true;
        }
        catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal assign mekanik_id pada kendaraan :" + e.getMessage());
            return false;
        }

    }

    public static boolean selesaiServis(Kendaraan kendaraan, Mekanik mekanik, int[] sparePartID) {
        Pelanggan pemilik = DataKendaraanPelanggan.getpelangganById(kendaraan.getPemilikId());
        Double biaya = kendaraan.biayaServis(sparePartID, pemilik.isMember());
        DataKaryawan.updateStatusMekanik(mekanik, StatusMekanik.Standby);
        return false;
    }

    public static boolean insertRiwayatServis(Kendaraan kendaraan, Mekanik mekanik, String tanggalMasuk, int riwayatInventarisID) {
        String sql = "INSERT INTO riwayat_servis (kendaraan_id, mekanik_id, tanggal_masuk, tanggal_selesai, riwayat_inventaris_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, kendaraan.getId());
            if (mekanik == null) {
                pstmt.setNull(2, Types.VARCHAR); // butuh kolom nullable
            } else {
                pstmt.setString(2, mekanik.getId());
            }
            pstmt.setString(3, tanggalMasuk);
            pstmt.setNull(4, Types.VARCHAR);
            pstmt.setInt(5, riwayatInventarisID);

            pstmt.executeUpdate();
            System.out.println("[TransaksiDB] Data riwayat servis berhasil ditambahkan.");
            return true;
        } catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal insert data: " + e.getMessage());
            return false;
        }
    }
}
