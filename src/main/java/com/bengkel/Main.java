package com.bengkel;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import com.bengkel.Class.InventarisTransaksi.RiwayatServis;
import com.bengkel.Class.InventarisTransaksi.Sparepart;
import com.bengkel.Class.Karyawan.Admin;
import com.bengkel.Class.Karyawan.Mekanik;
import com.bengkel.Class.Karyawan.Petugas;
import com.bengkel.Class.Karyawan.User;
import com.bengkel.Class.KendaraanPelanggan.Kendaraan;
import com.bengkel.Class.KendaraanPelanggan.Pelanggan;
import com.bengkel.MasterData.DataInventaris;
import com.bengkel.MasterData.DataKaryawan;
import com.bengkel.MasterData.DataKendaraanPelanggan;
import com.bengkel.MasterData.DataTransaksi;
import com.bengkel.Utils.TextUtils;
import javafx.application.Application;

import static com.bengkel.Utils.DBUtils.getConnection;


public class Main {

    public static List<User> staticUsersList = new ArrayList<>();
    public static List<Mekanik> staticMekanikList = new ArrayList<>();
    public static List<Kendaraan> staticKendaraanList = new ArrayList<>();
    public static List<Pelanggan> staticPelangganList = new ArrayList<>();
    public static List<Sparepart> staticSparepartList = new ArrayList<>();
    public static List<RiwayatServis> staticRiwayatServisList = new ArrayList<>();

    public static void main(String[] args) {

        // Jangan dihapus, baca data dari DB
        staticUsersList = DataKaryawan.getAllUsers();
        staticMekanikList = DataKaryawan.getAllMekanik();
        staticKendaraanList = DataKendaraanPelanggan.getAllKendaraan();
        staticPelangganList = DataKendaraanPelanggan.getAllPelanggan();
        staticSparepartList = DataInventaris.getAllSparepart();
        staticRiwayatServisList = DataTransaksi.getAllRiwayatService();
        Application.launch(MainApp.class, args);
    }

    static void printMain(String tex, boolean Succeed) {
        String Color = Succeed ? TextUtils.BLUE : TextUtils.RED;
        TextUtils.printAddresed("[Main]", Color, tex);
    }

    static void printMain(String tex) {
        String Color = TextUtils.BLUE;
        TextUtils.printAddresed("[Main]", Color, tex);
    }

    static void printlnMain(String tex, boolean Succeed) {
        String Color = Succeed ? TextUtils.BLUE : TextUtils.RED;
        TextUtils.printlnAddresed("[Main]", Color, tex);
    }

    static void printlnMain(String tex) {
        String Color = TextUtils.BLUE;
        TextUtils.printlnAddresed("[Main]", Color, tex);
    }

    static User login(String inputLogin, String inputPassword) {
        // Query menggunakan OR untuk mengecek apakah input cocok dengan id OR nama
        String sql = "SELECT id, username, password, admin FROM users WHERE (id = ? OR username = ?) AND password = ?";

        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Parameter 1 untuk ID, Parameter 2 untuk Nama (keduanya diisi argumen inputLogin)
            pstmt.setString(1, inputLogin);
            pstmt.setString(2, inputLogin);
            pstmt.setString(3, inputPassword);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String id = rs.getString("id");
                    String password = rs.getString("password");
                    String username = rs.getString("username");
                    boolean admin = rs.getBoolean("admin");

                    System.out.println("[Login] Berhasil masuk sebagai: '" + username + "' (ID: " + id + ")");
                    User user;
                    if(admin) {
                        user = new Admin(id, username, password);
                    }
                    else {
                        user = new Petugas(id, username, password);
                    }
                    return user; // return User pengguna
                }
            }

        } catch (SQLException e) {
            System.out.println("[Login Error] Gagal melakukan proses login: " + e.getMessage());
        }

        System.out.println("[Login] ID/Nama atau Password salah. Silakan coba lagi");
        return null;
    }

}