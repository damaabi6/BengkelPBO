package com.bengkel.Class.InventarisTransaksi;

import java.util.PrimitiveIterator;

public class RiwayatServis {
    private int id;
    private String kendaraanId;
    private String mekanikId;
    private String tanggalMasuk;
    private String tanggalSelesai;
    private String detailStrukHeader;
    private String detailStrukCenter;
    private String detailStrukFooter;

    public RiwayatServis(int id, String kendaraanId, String mekanikId, String tanggalMasuk, String tanggalSelesai, String detailStrukHeader, String detailStrukCenter, String detailStrukFooter) {
        this.id = id;
        this.kendaraanId = kendaraanId;
        this.mekanikId = mekanikId;
        this.tanggalMasuk = tanggalMasuk;
        this.tanggalSelesai = tanggalSelesai;
        this.detailStrukHeader = detailStrukHeader;
        this.detailStrukCenter = detailStrukCenter;
        this.detailStrukFooter = detailStrukFooter;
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

    public String getDetailStrukHeader() {
        return detailStrukHeader;
    }

    public String getDetailStrukCenter() {
        return detailStrukCenter;
    }

    public String getDetailStrukFooter() {
        return detailStrukFooter;
    }
}
