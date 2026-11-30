package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Inventaris.Sparepart;

public class Motor extends Kendaraan {
    private final static String JENIS = "Motor";

    public Motor(String pemilikId, String mekanikId, String tahun, String model, String merk) {
        super(pemilikId, mekanikId, tahun, model, merk);
    }

    @Override 
    public String jenis() {
        return JENIS;
    }
}