package com.bengkel.MasterData;

import com.bengkel.Class.InventarisTransaksi.RiwayatServis;
import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.KendaraanPelanggan.JenisKendaraan;
import com.bengkel.Class.KendaraanPelanggan.Kendaraan;
import com.bengkel.Class.KendaraanPelanggan.Pelanggan;
import com.bengkel.Enums.StatusKendaraan;
import com.bengkel.Enums.StatusMekanik;
import com.bengkel.Main;
import com.bengkel.Utils.DBUtils;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DataTransaksi {

    public static List<RiwayatServis> getAllRiwayatService() {
        List<RiwayatServis> listRiwayat = new ArrayList<>();
        String sql = "SELECT id, kendaraan_id, mekanik_id, tanggal_masuk, tanggal_selesai, detail_struk_header, detail_struk_center, detail_struk_footer FROM riwayat_servis";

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
                String header = rs.getString("detail_struk_header");
                String center = rs.getString("detail_struk_center");
                String footer = rs.getString("detail_struk_footer");

                RiwayatServis riwayatServis = new RiwayatServis(id, kendaraanId, mekanikId, tanggalMasuk, tanggalSelesai, header, center, footer);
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
            insertRiwayatServis(kendaraan, mekanik);
            if (!mekanik.getStatus().equals(StatusMekanik.Assigned))
                DataKaryawan.updateStatusMekanik(mekanik, StatusMekanik.Assigned);
            return true;
        }
        catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal assign mekanik_id pada kendaraan :" + e.getMessage());
            return false;
        }

    }

    public static boolean selesaiServis(Kendaraan kendaraan, Mekanik mekanik, Sparepart[] spareParts, Stage stage) {
        Pelanggan pemilik = DataKendaraanPelanggan.getpelangganById(kendaraan.getPemilikId());
        RiwayatServis rs = getRiwayatServisByKendaraanID(kendaraan.getId());
        if (pemilik == null || rs == null) {
            return false;
        }
        DataKaryawan.updateStatusMekanik(mekanik, StatusMekanik.Standby);
        DataKendaraanPelanggan.updateStatusKendaraan(kendaraan, StatusKendaraan.Selesai);
        outputStrukFirstTime(rs, spareParts, stage);
        return true;
    }

    public static boolean outputStrukFirstTime(RiwayatServis rs, Sparepart[] spareParts, Stage stage) {
        String tanggalMasuk = rs.getTanggalMasuk();
        String tanggalSelesai = LocalDateTime.now().toString();
        Kendaraan kendaraan = DataKendaraanPelanggan.getKendaraanById(rs.getKendaraanId());
        if(kendaraan == null) {return false;}
        Pelanggan pemilik = DataKendaraanPelanggan.getpelangganById(kendaraan.getPemilikId());
        Mekanik mekanik = DataKaryawan.getMekanikById(kendaraan.getMekanikId());
        if(pemilik == null || mekanik == null) {return false;}
        double sparepartMult = kendaraan.jenis().equals(JenisKendaraan.Mobil) ? 2 : 1;

        String detail1 = "HASIL SERVIS BENGKEL PBO\n" +
                "Tanggal Masuk: " + tanggalMasuk + "\n" +
                "Tanggal Selesai: " + tanggalSelesai + "\n" +
                "Pemilik: " + pemilik.getNama() + "\n" +
                "Mekanik: " + mekanik.getNama() + "\n" +
                "Model: " + kendaraan.getModel() + "\n" +
                "Merk: " + kendaraan.getMerk() + "\n" +
                "Detail Servis: \n";
        List<String> detailInventaris = new ArrayList<>();
        for (Sparepart sp : spareParts) {
            String tipe = sp.getTipe().toString();
            detailInventaris.add(tipe + "\n");
        }
        String detailInventarisFinal =  String.join("", detailInventaris);
        double hargaTotal = kendaraan.biayaServis(spareParts, pemilik.isMember());
        String totalHarga = "Harga Total: " + hargaTotal;

        Stage popupStageStruk = new Stage();
        popupStageStruk.initOwner(stage);
        popupStageStruk.initModality(Modality.APPLICATION_MODAL); // blok interaksi stage mainApp
        popupStageStruk.setTitle("Struk");

        Label labelHeader = new Label(detail1);
        Label labelCenter = new Label(detailInventarisFinal);
        Label labelFooter = new Label(totalHarga);
        VBox root = new VBox(10, labelHeader, labelCenter, labelFooter);
        popupStageStruk.setScene(new Scene(root, 350, 450));
        popupStageStruk.showAndWait();
        updateRiwayatServis(tanggalSelesai, detail1, detailInventarisFinal, totalHarga, rs);
        return true;
    }

    public static void outputStrukRiwayatServis(RiwayatServis rs, Stage stage) {
        Stage popupStageStruk = new Stage();
        popupStageStruk.initOwner(stage);
        popupStageStruk.initModality(Modality.APPLICATION_MODAL); // blok interaksi stage mainApp
        popupStageStruk.setTitle("Struk");
        Label labelHeader = new Label(rs.getDetailStrukHeader());
        Label labelCenter = new Label(rs.getDetailStrukCenter());
        Label labelFooter = new Label(rs.getDetailStrukFooter());
        VBox root = new VBox(10, labelHeader, labelCenter, labelFooter);
        popupStageStruk.setScene(new Scene(root, 350, 450));
        popupStageStruk.showAndWait();
    }

    public static boolean insertRiwayatServis(Kendaraan kendaraan, Mekanik mekanik) {
        String sql = "INSERT INTO riwayat_servis (kendaraan_id, mekanik_id, tanggal_masuk) "
                + "VALUES (?, ?, ?)";

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, kendaraan.getId());
            pstmt.setString(2, mekanik.getId());
            pstmt.setString(3, LocalDateTime.now().toString());

            pstmt.executeUpdate();
            System.out.println("[TransaksiDB] Data riwayat servis berhasil ditambahkan.");
            Main.staticRiwayatServisList = getAllRiwayatService();
            return true;
        } catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal insert data: " + e.getMessage());
            return false;
        }
    }

    public static boolean updateRiwayatServis(String tanggalSelesai, String header, String center, String footer, RiwayatServis rs) {
        String sql = "UPDATE riwayat_servis SET tanggal_selesai = ?, detail_struk_header = ?, detail_struk_center = ?, detail_struk_footer = ? WHERE id = ?";
        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tanggalSelesai);
            pstmt.setString(2, header);
            pstmt.setString(3, center);
            pstmt.setString(4, footer);
            pstmt.setInt(5, rs.getId());

            pstmt.executeUpdate();
            System.out.println("[TransaksiDB] Data riwayat servis berhasil diupdate.");
            Main.staticRiwayatServisList = getAllRiwayatService();
            return true;
        } catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal update data riwayat servis: " + e.getMessage());
            return false;
        }
    }

    public static RiwayatServis getRiwayatServisByID(int id) {
        for (RiwayatServis rs : Main.staticRiwayatServisList) {
            if (rs.getId() == id) return rs;
        }
        return null;
    }

    public static RiwayatServis getRiwayatServisByKendaraanID(String id) {
        for (RiwayatServis rs : Main.staticRiwayatServisList) {
            if (rs.getKendaraanId().equals(id)) return rs;
        }
        return null;
    }

    public static void deleteRiwayatServis(int id) {
        String sql = "DELETE FROM riwayat_servis WHERE (id = ?)";

        try (Connection conn = DBUtils.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int barisTerhapus = pstmt.executeUpdate();

            if (barisTerhapus > 0) {
                System.out.println("[TransaksiDB] Berhasil menghapus riwayat dengan ID: " + id);
            } else {
                System.out.println("[TransaksiDB Error] Data dengan ID tersebut tidak ditemukan.");
            }

        } catch (SQLException e) {
            System.out.println("[TransaksiDB Error] Gagal menghapus data: " + e.getMessage());
        }
    }


}
