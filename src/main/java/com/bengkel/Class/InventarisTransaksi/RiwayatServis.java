package com.bengkel.Class.InventarisTransaksi;

import java.util.PrimitiveIterator;

public class RiwayatServis {
    private int id;
    private String kendaraanId;
    private String mekanikId;
    private String tanggalMasuk;
    private String tanggalSelesai;
    private int riwayatInventarisId;

    public RiwayatServis(int id, String kendaraanId, String mekanikId, String tanggalMasuk, String tanggalSelesai, int riwayatInventarisId) {
        this.id = id;
        this.kendaraanId = kendaraanId;
        this.mekanikId = mekanikId;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalSelesai = tanggalSelesai;
        this.riwayatInventarisId = riwayatInventarisId;
    }

    public int getId() {
        return id;
    }

    public String getKendaraanId() {
        return kendaraanId;
    }

    public String getMekanikId() {
        return mekanikId;
    }

    public String getTanggalMasuk() {
        return tanggalMasuk;
    }

    public String getTanggalSelesai() {
        return tanggalSelesai;
    }

    public int getRiwayatInventarisId() {
        return riwayatInventarisId;
    }
}
