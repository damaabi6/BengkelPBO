package com.bengkel.Class.KendaraanPelanggan;

public class JenisKendaraan {
    public static final String Mobil = "Mobil";
    public static final String Motor = "Motor";
    public static final String Sepeda = "Sepeda";

    public static boolean Bermesin(String jenis) {
        return !jenis.equals(Sepeda);
    }
}
