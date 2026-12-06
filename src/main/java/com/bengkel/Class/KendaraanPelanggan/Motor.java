package com.bengkel.Class.KendaraanPelanggan;

import com.bengkel.Class.Inventaris.Sparepart;

public class Motor extends Kendaraan {

    public Motor(String id, String pemilikId, String mekanikId, String tahun, String model, String merk) {
        super(id, pemilikId, mekanikId, tahun, model, merk);
    }

    @Override 
    public String jenis() {
        return JenisKendaraan.Motor;
    }
}