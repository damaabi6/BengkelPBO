package com.bengkel.Class.InventarisTransaksi;

public class RiwayatInventaris {
    private int id;
    private String tanggal;
    private String sparepart;
    private int perubahan;

    public RiwayatInventaris(int id, String tanggal, String sparepart, int perubahan) {
        this.id = id;
        this.tanggal = tanggal;
        this.sparepart = sparepart;
        this.perubahan = perubahan;
    }

    public int getId() {
        return id;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getSparepart() {
        return sparepart;
    }

    public int getPerubahan() {
        return perubahan;
    }

}
